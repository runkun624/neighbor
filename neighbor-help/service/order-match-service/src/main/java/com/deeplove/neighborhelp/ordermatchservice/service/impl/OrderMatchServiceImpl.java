package com.deeplove.neighborhelp.ordermatchservice.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.community.common.core.type.Gender;
import com.deeplove.neighborhelp.ordermatchservice.service.IOrderMatchService;
import com.deeplove.neighborhelp.order.service.api.RemoteOrderService;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.ordermatch.service.api.model.CommunityOrderVo;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.deeplove.neighborhelp.ordermatch.service.api.constant.OrderMatchConstant.GEO_LEVEL_NUM;
import static com.deeplove.neighborhelp.ordermatch.service.api.constant.OrderMatchConstant.ORDER_MATCH_REDIS_GEO_PREFIX;
import static com.deeplove.neighborhelp.ordermatch.service.api.constant.OrderMatchConstant.WORKER_MATCH_REDIS_GEO_PREFIX;

import com.deeplove.neighborhelp.ordermatch.service.api.model.WorkerVo;

/**
 * @Author wangxinran1
 * @Date 2025/3/23 11:10
 **/
@Slf4j
@Service
public class OrderMatchServiceImpl implements IOrderMatchService {
    @Autowired
    RedisService redisService;

    @Autowired(required = false)
    RemoteOrderService remoteOrderService;

    @Autowired(required = false)
    IUserClient userClient;

    @Override
    public List<CommunityOrderVo> getNearbyOrderList(int level, String centGeoHash) {
        long userId = (long) StpUtil.getLoginId();
        if (userId == 0) {
            log.error("getNearbyOrderList getLoginId error");
            return new ArrayList<>();
        }
        return getOrderVoList(centGeoHash, level, userId);
    }

    @Override
    public Map<String, List<WorkerVo>> getNearbyWorkerList(int level, String centGeoHash) {
        String prefix = centGeoHash.substring(0, GEO_LEVEL_NUM - level);
        String geoWorkerRedisKey = WORKER_MATCH_REDIS_GEO_PREFIX + prefix;
        List<WorkerVo> workerVos = getWorkVoFromRedis(geoWorkerRedisKey);
        if (!CollectionUtils.isEmpty(workerVos)) {
            return workerVos.stream()
                    .collect(Collectors.groupingBy(WorkerVo::getGeoHash));
        }
        // TODO 依赖用户模块接口过多
        return new HashMap<>();
    }

    private List<WorkerVo> getWorkVoFromRedis(String geoWorkerRedisKey) {
        return redisService.getCacheList(geoWorkerRedisKey);
    }

    private List<CommunityOrderVo> getOrderVoList(String centGeoHash, int level, long userId) {
        // 1 从缓存中获取
        String prefix = centGeoHash.substring(0, GEO_LEVEL_NUM - level);
        String geoOrderRedisKey = ORDER_MATCH_REDIS_GEO_PREFIX + prefix;
        List<CommunityOrderVo> orderVoList = getOrderFromRedis(geoOrderRedisKey, userId);
        if (!CollectionUtils.isEmpty(orderVoList)) {
            return orderVoList;
        }
        // 2 从订单管理模块接口查询，
        orderVoList = getOrderFromOrderService(userId, centGeoHash, level);
        if (!CollectionUtils.isEmpty(orderVoList)) {
            redisService.setCacheList(geoOrderRedisKey, orderVoList.stream()
                    .map(CommunityOrderVo::getOrderId).toList());
        }
        return CollectionUtils.isEmpty(orderVoList) ? new ArrayList<>() : orderVoList;
    }

    private List<CommunityOrderVo> getOrderFromOrderService(long userId, String centGeoHash, int level) {
        // 包含两部分，一部分定向订单，一部分附近匹配订单，
        List<OrderDetail> directOrderList = remoteOrderService.getDirectOrderList(userId).getData();
        // 匹配订单需要根据worker属性过滤
        List<OrderDetail> nearbyOrderList = remoteOrderService.getNearbyOrderList(userId, centGeoHash, level).getData();
        User user = (User) userClient.getUserPublicProfile(userId).getData();
        nearbyOrderList = filterMatchOrder(nearbyOrderList, user);
        List<CommunityOrderVo> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(directOrderList)) {
            result.addAll(directOrderList.stream().map(CommunityOrderVo::new).collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(nearbyOrderList)) {
            result.addAll(nearbyOrderList.stream().map(CommunityOrderVo::new).collect(Collectors.toList()));
        }
        return result;
    }

    private List<OrderDetail> filterMatchOrder(List<OrderDetail> nearbyOrderList, User user) {
        // tag 性别直接过滤
        nearbyOrderList = nearbyOrderList.stream().filter(orderDetail -> filterTagAndSex(orderDetail, user))
                .toList();

        // age 和 rate 如果滤完没有了，需要回退
        // TODO 依赖其他模块接口
        List<OrderDetail> result = nearbyOrderList.stream().filter(
                orderDetail -> filterAgeAndRate(orderDetail, user)
        ).toList();
        if (CollectionUtils.isEmpty(result)) {
            result = nearbyOrderList;
        }
        return result;
    }


    private boolean filterAgeAndRate(OrderDetail orderDetail, User user) {
        // 过滤年龄
        if (user.getBirthday() != null) {
            int age = LocalDateTime.now().getYear() - user.getBirthday().getYear();
            if (age < orderDetail.getPreferMinAge() || age > orderDetail.getPreferMaxAge()) {
                return false;
            }
        }
        // 过滤好评 TODO
        return true;
    }


    private boolean filterTagAndSex(OrderDetail orderDetail, User user) {
        if (orderDetail.getBroadcast() != null && !orderDetail.getBroadcast()) {
            return true;
        }
        if (orderDetail.getPreferGender() != null || orderDetail.getPreferGender() != Gender.unknow) {
            if (orderDetail.getPreferGender().getValue() == Integer.parseInt(user.getSex())) {
                return false;
            }
        }
        // TODO 过滤tag
        return false;
    }

    /**
     * 前缀匹配key
     *
     * @param geoOrder 前缀
     * @param userId
     * @return
     */
    private List<CommunityOrderVo> getOrderFromRedis(String geoOrder, long userId) {
        List<Long> orderIdList = redisService.getCacheList(geoOrder);
        if (CollectionUtils.isEmpty(orderIdList)) {
            return List.of();
        }
        List<OrderDetail> orders = remoteOrderService.getOrderListByIdList(orderIdList).getData();
        if (CollectionUtils.isEmpty(orders)) {
            return List.of();
        }
        orders = filterMatchOrder(orders, (User) userClient.getUserPublicProfile(userId).getData());
        return orders.stream().map(CommunityOrderVo::new).collect(Collectors.toList());
    }
}
