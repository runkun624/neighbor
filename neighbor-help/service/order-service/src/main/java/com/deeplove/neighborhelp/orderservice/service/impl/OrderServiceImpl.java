package com.deeplove.neighborhelp.orderservice.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.community.common.core.type.UserCreditNotifyEvent;
import com.deeplove.community.common.core.type.UserOrderNotifyEvent;
import com.deeplove.community.common.core.service.KafkaProducerService;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrderDto;
import com.deeplove.neighborhelp.order.service.api.model.DelayOrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderSelect;
import com.deeplove.neighborhelp.order.service.api.model.OrderTag;
import com.deeplove.neighborhelp.order.service.api.model.WorkerFinishInfo;
import com.deeplove.neighborhelp.order.service.api.model.WorkerServiceEvidence;
import com.deeplove.neighborhelp.order.service.api.model.WorkerStartInfo;
import com.deeplove.community.common.core.exceptionhandle.exceptions.OrderOperateFailException;
import com.deeplove.neighborhelp.ordermatch.service.api.constant.OrderMatchConstant;
import com.deeplove.neighborhelp.orderservice.dto.DirectOrderDto;
import com.deeplove.neighborhelp.order.service.api.model.OrderStatusStats;
import com.deeplove.neighborhelp.orderservice.mapper.OrderMapper;
import com.deeplove.neighborhelp.orderservice.mapper.OrderSelectMapper;
import com.deeplove.neighborhelp.orderservice.mapper.OrderTagMapper;
import com.deeplove.neighborhelp.orderservice.mapper.WorkerServiceEvidenceMapper;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import com.deeplove.neighborhelp.orderservice.util.OrderSnUtil;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.deeplove.community.common.core.constant.RedisKeyConstants;
import com.deeplove.community.common.core.type.OrderStatus;
import org.springframework.util.CollectionUtils;


import ch.hsr.geohash.GeoHash;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.deeplove.community.common.core.constant.KafkaTopicConstant.ORDER_NOTIFY_TOPIC;
import static com.deeplove.community.common.core.constant.KafkaTopicConstant.USER_CHARITY_SCORE_NOTIFY_TOPIC;
import static com.deeplove.community.common.core.constant.KafkaTopicConstant.USER_CREDIT_NOTIFY_TOPIC;
import static com.deeplove.community.common.core.response.ApiResponse.ORDER_NOTFOUND;
import static com.deeplove.community.common.core.response.ApiResponse.ORDER_OPERATE_ERROR;
import static com.deeplove.community.common.core.response.ApiResponse.ORDER_OWNERROR;
import static com.deeplove.community.common.core.response.ApiResponse.ORDER_STATUS_ERROR;
import static com.deeplove.neighborhelp.order.service.api.constant.OrderConstant.GEO_HASH_LENGTH;
import static com.deeplove.neighborhelp.order.service.api.constant.OrderConstant.ORDER_DETAIL_REDIS_PREFIX;
import static com.deeplove.neighborhelp.order.service.api.constant.OrderConstant.ORDER_REDIS_LOCK;

/**
 * order服务接口实现
 **/
@Slf4j
@Service
public class OrderServiceImpl implements IOrderService {
    @Autowired
    OrderMapper orderMapper;

    @Autowired
    OrderTagMapper orderTagMapper;

    @Autowired
    OrderSelectMapper orderSelectMapper;

    @Autowired(required = false)
    IUserClient userClient;

    @Autowired
    RedisService redisService;

    @Autowired
    RedissonClient redissonClient;

    @Autowired(required = false)
    private KafkaProducerService producerService;

    @Autowired
    WorkerServiceEvidenceMapper workerServiceEvidenceMapper;

    @Override
    public List<OrderDetail> getDirectOrderListByWorkerId(long workerId) {
        LambdaQueryWrapper<OrderSelect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderSelect::getWorkerId, workerId);
        List<OrderSelect> selectList = orderSelectMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(selectList)) {
            return new ArrayList<>();
        }
        List<OrderDetail> result = getOrderListByIdList(selectList.stream().map(OrderSelect::getOrderId).toList());
        return result;
    }

    @Override
    public List<OrderDetail> getNearbyOrderList(String geohash, int level) {
        if (geohash == null || geohash.length() != 12 || level <= 0 || level > 3) {
            throw new IllegalArgumentException("Invalid geohash or level");
        }
        // 获取前level位的前缀
        String prefix = geohash.substring(0, OrderMatchConstant.GEO_LEVEL_NUM - level);
        LambdaQueryWrapper<CommunityOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(CommunityOrder::getLatLon, prefix);
        // 前缀匹配个数排序返回
        List<CommunityOrder> result = orderMapper.selectList(wrapper);
        result.sort(Comparator.comparingInt(order ->
                getMatchLength(order.getLatLon(), geohash)));
        Collections.reverse(result);
        return result.stream().map(this::getOrderDetail).toList();
    }

    @Override
    public List<OrderDetail> getOrderListByIdList(List<Long> orderIdList) {
        if (CollectionUtils.isEmpty(orderIdList)) {
            return Collections.emptyList();
        }
        return orderIdList.stream().filter(id -> id != null && id > 0)
                .map(this::getOrderDetail).toList();
    }

    @Override
    @Transactional
    public boolean addDirectOrder(DirectOrderDto orderDto) {
        if (orderDto == null || orderDto.getOrderDto() == null || CollectionUtils.isEmpty(orderDto.getWorkerIdList())) {
            log.error("Invalid orderDto {}", JSON.toJSONString(orderDto));
            throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
        }
        CommunityOrder order = createOrder(orderDto.getOrderDto());
        order.setBroadcast(false);
        if (orderMapper.insert(order) <= 0) {
            throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
        }
        addOrderSelect(orderDto, order);
        addOrderTag(orderDto.getOrderDto(), order);
        return false;
    }

    // TODO获取tag内容
    private void addOrderTag(CommunityOrderDto orderDto, CommunityOrder order) {
        for (Long tagId : orderDto.getSkillIds()) {
            int result = orderTagMapper.insert(OrderTag.builder()
                            .tagId(tagId).orderId(order.getId())
                    .build());
            if (result <= 0) {
                throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
            }
        }
    }

    private void addOrderSelect(DirectOrderDto orderDto, CommunityOrder order) {
        List<Long> workerIdList = orderDto.getWorkerIdList();
        for (Long workerId : workerIdList) {
            OrderSelect orderSelect = OrderSelect.builder()
                    .orderId(order.getId())
                    .workerId(workerId)
                    .build();
            int result = orderSelectMapper.insert(orderSelect);
            if (result <= 0) {
                throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
            }
        }
    }

    private CommunityOrder createOrder(CommunityOrderDto orderDto) {
        UserProfileVo user;
        if (isDev()) {
            user = new UserProfileVo();
            user.setUserId(123L);
        } else {
            user = userClient.getUserPublicProfile(getUserId()).getData();
        }
        CommunityOrder order = new CommunityOrder();
        BeanUtils.copyProperties(orderDto, order);
        order.setUserId(user.getUserId());
        order.setOrderStatus(OrderStatus.PUBLISHED.getStatus());
        order.setOrderSn(OrderSnUtil.getOrderSn(user.getUserId()));
        order.setLatLon(getLatlon(orderDto));
        return order;
    }

    @Override
    @Transactional
    public boolean cancelOrder(Long orderId) {
        String lockKey = ORDER_REDIS_LOCK + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            CommunityOrder order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new OrderOperateFailException(ORDER_NOTFOUND);
            }
            // 2. 验证用户所有权
            if (!order.getUserId().equals(getUserId())) {
                throw new OrderOperateFailException(ORDER_OWNERROR);
            }

            // 状态为未接单，则直接取消
            if (order.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
                return updateOrderStatus(order);
            }
            if (order.getOrderStatus() == OrderStatus.ACCEPTED.getStatus()) {
                String payStatus = getPayStatus(orderId);
                if (StringUtils.isNotBlank(payStatus)) {
                    throw new OrderOperateFailException(ApiResponse.ORDER_ACCEPTED);
                } else {
                    updateOrderStatus(order);
                    sendOrderMsg(order, UserOrderNotifyEvent.orderCancel);
                }
                return true;
            }
            throw new OrderOperateFailException(ApiResponse.ORDER_STARTED);
        } finally {
            lock.unlock();
        }
    }

    // TODO 调用支付模块
    private String getPayStatus(Long orderId) {
        return "";
    }

    private boolean updateOrderStatus(CommunityOrder order) {
        // 4. 更新状态
        order.setOrderStatus(OrderStatus.CANCELED.getStatus());
        order.setWorkerId(null);
        int updated = orderMapper.updateById(order); // 自动处理乐观锁版本号
        // TODO 考虑redis操作失败的场景
        redisService.deleteObject(ORDER_DETAIL_REDIS_PREFIX + order.getId());
        // 可选的更新结果检查
        if (updated == 0) {
            throw new ConcurrentModificationException("Order update failed due to concurrent modification");
        }
        return true;
    }

    @Override
    public OrderDetail getOrderDetailForWorker(Long id) {
        return getOrderDetail(id);
    }

    @Override
    @Transactional
    public boolean workerStartOrder(Long orderId, WorkerStartInfo workerStartInfo) {
        String lockKey = ORDER_REDIS_LOCK + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            CommunityOrder order = orderMapper.selectById(orderId);
            checkOrderCanOperateByWorker(orderId, order, OrderStatus.ACCEPTED.getStatus());
            order.setOrderStatus(OrderStatus.STARTED.getStatus());
            int update = orderMapper.updateById(order);
            if (update > 0) {
                String redisKey = ORDER_DETAIL_REDIS_PREFIX + orderId;
                redisService.deleteObject(redisKey);
            } else {
                throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
            }
            int insert = workerServiceEvidenceMapper.insert(
                    WorkerServiceEvidence.builder()
                            .orderId(order.getId())
                            .addressName(workerStartInfo.getAddress())
                            .address(workerStartInfo.getAddress())
                            .photoUrl(workerStartInfo.getUrl())
                            .latLon(workerStartInfo.getLatLon())
                            .build()
            );
            if (insert == 0) {
                throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
            }
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    @Transactional
    public boolean workerFinishOrder(Long orderId, WorkerFinishInfo workerFinishInfo) {
        // 1 修改订单为完成
        String lockKey = ORDER_REDIS_LOCK + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            CommunityOrder order = orderMapper.selectById(orderId);
            checkOrderCanOperateByWorker(orderId, order, OrderStatus.STARTED.getStatus());
            order.setOrderStatus(OrderStatus.ENDED.getStatus());
            order.setVoluntary(workerFinishInfo.getType() == WorkerFinishInfo.WorkFinishType.voluntary.getValue());
            int update = orderMapper.updateById(order);
            if (update > 0) {
                String redisKey = ORDER_DETAIL_REDIS_PREFIX + orderId;
                redisService.deleteObject(redisKey);
            } else {
                throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
            }
        } finally {
            lock.unlock();
        }

        finishHandle(orderId, workerFinishInfo);
        return true;
    }

    private void finishHandle(Long orderId, WorkerFinishInfo workerFinishInfo) {
        long userId = getUserId();
        // 2 增加用户的skill
        addSkill(workerFinishInfo.getTags(), userId);
        CommunityOrder order = orderMapper.selectById(orderId);
        // 3 发送kafka消息
        if (workerFinishInfo.getType() ==  WorkerFinishInfo.WorkFinishType.voluntary.getValue()) {
            sendCharityScoreMsg(order, userId);
        } else {
            sendCreditMsg(order, userId);
        }
        sendOrderMsg(order, UserOrderNotifyEvent.orderFinish);
    }

    private static long getUserId() {
        return isDev() ? 222L : StpUtil.getLoginIdAsLong();
    }

    private void sendCreditMsg(CommunityOrder order, long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("userId", userId);
        data.put("score", order.getPrice());
        data.put("change_type", UserCreditNotifyEvent.add);
        if (producerService != null) {
            producerService.send(USER_CREDIT_NOTIFY_TOPIC, JSON.toJSONString(data));
        }
    }

    private void sendCharityScoreMsg(CommunityOrder order, long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("userId", userId);
        data.put("score", order.getPrice());
        if (producerService != null) {
            producerService.send(USER_CHARITY_SCORE_NOTIFY_TOPIC, JSON.toJSONString(data));
        }
    }

    private void sendOrderMsg(CommunityOrder order, UserOrderNotifyEvent event) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("userId", order.getUserId());
        data.put("event_type", event);
        if (producerService != null) {
            producerService.send(ORDER_NOTIFY_TOPIC, JSON.toJSONString(data));
        }
    }

    // TODO
    private void addSkill(Set<String> tags, long userId) {
    }

    private static void checkOrderCanOperateByWorker(Long orderId, CommunityOrder order, int status) {
        if (order == null) {
            throw new OrderOperateFailException(ORDER_NOTFOUND);
        }
        // 2. 验证用户所有权
        if (!order.getWorkerId().equals(getUserId())) {
            throw new OrderOperateFailException(ORDER_OWNERROR);
        }

        // 3. 验证订单状态
        if (order.getOrderStatus() != status) {
            throw new OrderOperateFailException(ORDER_STATUS_ERROR);
        }
    }

    private String getLatlon(CommunityOrderDto orderDto) {
        double lat = orderDto.getLatitude(); // 纬度坐标
        double lon = orderDto.getLongitude(); // 经度坐标

        int precision = GEO_HASH_LENGTH; // Geohash编码字符的长度（最大为12）
        GeoHash geoHash = GeoHash.withCharacterPrecision(lat, lon, precision);
        return geoHash.toBase32();
    }

    private OrderDetail getOrderDetail(Long orderId) {
        // 1 优先从缓存查询
        String redisKey = ORDER_DETAIL_REDIS_PREFIX + orderId;
        OrderDetail orderDetail = redisService.getCacheObject(redisKey, OrderDetail.class);
        if (orderDetail != null) {
            return orderDetail;
        }
        LambdaQueryWrapper<CommunityOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityOrder::getId, orderId);
        CommunityOrder order = orderMapper.selectOne(wrapper);
        OrderDetail orderDetail1 =  getOrderDetail(order);
        // 只有publish的加入缓存
        if (order != null && order.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
            redisService.setCacheObject(redisKey, orderDetail1);
        }
        return orderDetail1;
    }

    private OrderDetail getOrderDetail(CommunityOrder order) {
        UserProfileVo user;
        if (isDev()) {
            user = new UserProfileVo();
            user.setUserId(123L);
        } else {
            user  = userClient.getUserPublicProfile(order.getUserId()).getData();
        }
        LambdaQueryWrapper<OrderTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderTag::getOrderId, order.getId());
        List<OrderTag> tagList = orderTagMapper.selectList(wrapper);
        return new OrderDetail(order, user.getRealName(),
                tagList.stream().map(OrderTag::getTagName).toList());
    }

    private static boolean isDev() {
        return SpringUtils.getBean(Environment.class).getActiveProfiles()[0].equals("dev");
    }

    @Override
    public OrderStatusStats getOrderStatusStats() {
        if(!(StpUtil.getLoginId() instanceof Long userId)){
            return new OrderStatusStats();
        }
        OrderStatusStats stats = orderMapper.selectOrderStatusStats(userId);
        if (stats == null) {
            return new OrderStatusStats();
        }
        return stats;
    }

    @Override
    @Transactional
    public Boolean updateOrderDetail(Long orderId, CommunityOrder order) {
        CommunityOrder orderDetail = orderMapper.selectById(orderId);
        if(orderDetail.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()){
            order.setUserId(getUserId());
            int rows = orderMapper.updateById(order);
            String key = String.format(RedisKeyConstants.ORDER_DETAIL_KEY_FORMAT, orderId);
            redisService.setCacheObject(key, orderDetail);
            return rows != 0;
        }
        order.setUserId(orderId);
        int rows = orderMapper.updateById(order);
        return rows != 0;
    }

    @Override
    @Transactional
    public Boolean createBroadcastOrder(CommunityOrderDto order) {
        CommunityOrder communityOrder = createOrder(order);
        communityOrder.setBroadcast(true);
        int rows = orderMapper.insert(communityOrder);
        addOrderTag(order, communityOrder);
        String key = String.format(RedisKeyConstants.ORDER_DETAIL_KEY_FORMAT, order.getId());
        redisService.setCacheObject(key, order);
        return rows != 0;
    }

    @Override
    public List<OrderTag> getOrderTagListByOrder(Long id) {
        LambdaQueryWrapper<OrderTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderTag::getOrderId, id);
        return orderTagMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public Boolean updateTagToOrder(Long id, List<OrderTag> orderTagList) {
        if (CollectionUtils.isEmpty(orderTagList)) {
            throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
        } else {
            getOrderDetail(id);
        }
        orderTagList.removeIf(tag -> tag.getId() <= 0 || StringUtils.isBlank(tag.getTagName()));
        LambdaQueryWrapper<OrderTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderTag::getOrderId, id);
        orderTagMapper.delete(wrapper);
        for (OrderTag orderTag : orderTagList) {
            orderTag.setOrderId(id);
            orderTagMapper.insert(orderTag);
        }
        return true;
    }

    @Override
    public List<OrderDetail> getOrderListForWorker(OrderDetail orderDetail) {
        long workerId = getUserId();
        CommunityOrder communityOrder = new CommunityOrder();
        BeanUtils.copyProperties(orderDetail, communityOrder);
        communityOrder.setWorkerId(workerId);
        return getOrderDetails(communityOrder);
    }

    @Override
    public List<OrderDetail> getOrderListForUser(CommunityOrder communityOrder) {
        long userId = getUserId();
        communityOrder.setUserId(userId);
        return getOrderDetails(communityOrder);
    }

    @Override
    public List<DelayOrderDetail> getDelayOrderList(Long workerId) {
        return List.of();
    }

    private List<OrderDetail> getOrderDetails(CommunityOrder communityOrder) {
        LambdaQueryWrapper<CommunityOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.setEntity(communityOrder);
        queryWrapper.orderByDesc(CommunityOrder::getUpdateTime);
        List<CommunityOrder> orders = orderMapper.selectList(queryWrapper);
        return orders.stream().map(this::getOrderDetail).toList();
    }


    private int getMatchLength(String orderGeo, String geohash) {
        if (StringUtils.isEmpty(orderGeo) || StringUtils.isEmpty(geohash)) {
            return 0;
        }
        return getCommonPrefix(orderGeo, geohash).length();
    }

    private String getCommonPrefix(String str1, String str2) {
        int minLength = Math.min(str1.length(), str2.length());
        for (int i = 0; i < minLength; i++) {
            if (str1.charAt(i) != str2.charAt(i)) {
                return str1.substring(0, i);
            }
        }
        return str1.substring(0, minLength);
    }

    @Override
    @Transactional
    public boolean workerCancelOrder(Long orderId) {
        CommunityOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new OrderOperateFailException(ORDER_NOTFOUND);
        }
        // 2. 验证用户所有权
        if (!order.getUserId().equals(getUserId())) {
            throw new OrderOperateFailException(ORDER_OWNERROR);
        }
        //更新订单信息
        order.setOrderStatus(OrderStatus.PUBLISHED.getStatus());
        order.setWorkerId(null);
        orderMapper.updateById(order);
        //获取order_detail 存入redis
        String redisKey = ORDER_DETAIL_REDIS_PREFIX + orderId;
        OrderDetail orderDetail=getOrderDetail(order);
        if (order != null && order.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
            redisService.setCacheObject(redisKey, orderDetail);
        }
        //发送减少邻工信誉积分的消息到kafka
        sendCreditSubtractMsg(order,getUserId());
        //发送取消订单的消息到kafka
        sendOrderMsg(order, UserOrderNotifyEvent.orderCancel);
        //释放订单分布式锁
        String lockKey = ORDER_REDIS_LOCK + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        lock.unlock();
        return true;
    }
    private void sendCreditSubtractMsg(CommunityOrder order, long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("userId", userId);
        data.put("score", order.getPrice());
        data.put("change_type", UserCreditNotifyEvent.subtract);
        if (producerService != null) {
            producerService.send(USER_CREDIT_NOTIFY_TOPIC, JSON.toJSONString(data));
        }
    }

}
