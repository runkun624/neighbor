package cn.mcug.communityProject.ordermatchservice.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.mcug.communityProject.order.service.api.RemoteOrderService;
import cn.mcug.communityProject.order.service.api.model.CommunityOrder;
import cn.mcug.communityProject.ordermatch.service.api.model.CommunityOrderVo;
import cn.mcug.communityProject.ordermatchservice.service.IOrderMatchService;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.userService.infrastructure.feignClient.IUserClient;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.mcug.communityProject.ordermatch.service.api.constant.OrderMatchConstant.ORDER_MATCH_GEO_PREFIX;

/**
 * @Author wangxinran1
 * @Date 2025/3/23 11:10
 **/
@Slf4j
@Service
public class OrderMatchServiceImpl implements IOrderMatchService {
    @Autowired
    RedisService redisService;

    @Autowired
    RemoteOrderService remoteOrderService;

    @Autowired
    IUserClient userClient;

    @Override
    public List<CommunityOrderVo> getNearbyOrderList(int level, String centGeoHash) {
        long userId = (long) StpUtil.getLoginId();
        if (userId == 0) {
            log.error("getNearbyOrderList getLoginId error");
            return new ArrayList<>();
        }
        List<CommunityOrderVo> orderVoList = getOrderVoList(centGeoHash, level, userId);
        if (!CollectionUtils.isEmpty(orderVoList)) {
            // 更新缓存
        }
        return orderVoList;
    }

    private List<CommunityOrderVo> getOrderVoList(String centGeoHash, int level, long userId) {
        // 1 从缓存中获取
        String geoOrder = ORDER_MATCH_GEO_PREFIX + centGeoHash;
        List<CommunityOrderVo> orderVoList = getOrderFromRedis(geoOrder, level);
        if (!CollectionUtils.isEmpty(orderVoList)) {
            return orderVoList;
        }
        // 2 从订单管理模块接口查询，
        orderVoList = getOrderFromOrderService(userId, centGeoHash, level);
        return CollectionUtils.isEmpty(orderVoList) ? new ArrayList<>() : orderVoList;
    }

    private List<CommunityOrderVo> getOrderFromOrderService(long userId, String centGeoHash, int level) {
        // 包含两部分，一部分定向订单，一部分附近匹配订单
        List<CommunityOrder> directOrderList = remoteOrderService.getDirectOrderList(userId).getData();
        List<CommunityOrder> nearbyOrderList = remoteOrderService.getNearbyOrderList(userId, centGeoHash, level).getData();
        List<CommunityOrderVo> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(directOrderList)) {
            result.addAll(directOrderList.stream().map(this::getCommunityOrderVo).collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(nearbyOrderList)) {
            result.addAll(nearbyOrderList.stream().map(this::getCommunityOrderVo).collect(Collectors.toList()));
        }
        return result;
    }

    private CommunityOrderVo getCommunityOrderVo(CommunityOrder communityOrder) {
        User user = userClient.getUserPublicProfile(communityOrder.getUserId()).getBody().getData();
        return new CommunityOrderVo(communityOrder, user.getUserName());
    }

    private List<CommunityOrderVo> getOrderFromRedis(String geoOrder, int level) {
        return List.of();
    }
}
