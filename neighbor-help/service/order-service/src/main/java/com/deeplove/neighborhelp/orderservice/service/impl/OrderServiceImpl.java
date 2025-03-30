package com.deeplove.neighborhelp.orderservice.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.community.common.core.type.UserOrderNotifyEvent;
import com.deeplove.community.common.core.service.KafkaProducerService;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrderDto;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderSelect;
import com.deeplove.neighborhelp.order.service.api.model.OrderTag;
import com.deeplove.neighborhelp.orderservice.controller.exceptionhandle.OrderOperateFailException;
import com.deeplove.neighborhelp.orderservice.dto.DirectOrderDto;
import com.deeplove.neighborhelp.order.service.api.model.OrderStatusStats;
import com.deeplove.neighborhelp.orderservice.mapper.OrderMapper;
import com.deeplove.neighborhelp.orderservice.mapper.OrderSelectMapper;
import com.deeplove.neighborhelp.orderservice.mapper.OrderTagMapper;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import com.deeplove.neighborhelp.orderservice.util.OrderSnUtil;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.deeplove.neighborhelp.order.service.api.constant.OrderConstant.*;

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

    @Autowired
    IUserClient userClient;

    @Autowired
    RedisService redisService;

    @Autowired
    RedissonClient redissonClient;

    @Autowired(required = false)
    private KafkaProducerService producerService;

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
        String prefix = geohash.substring(0, level);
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
            return false;
        }
        CommunityOrder order = createOrder(orderDto.getOrderDto());
        order.setBroadcast(false);
        orderMapper.insert(order);
        List<Long> workerIdList = orderDto.getWorkerIdList();
        for (Long workerId : workerIdList) {
            OrderSelect orderSelect = OrderSelect.builder()
                    .orderId(order.getId())
                    .workerId(workerId)
                    .build();
            orderSelectMapper.insert(orderSelect);
        }
        return false;
    }

    private CommunityOrder createOrder(CommunityOrderDto orderDto) {
        User user;
        if (SpringUtils.getBean(Environment.class).getActiveProfiles()[0].equals("dev")) {
            user = new User();
            user.setUserId(123L);
        } else {
            user = (User) userClient.getUserPublicProfile(StpUtil.getLoginIdAsLong()).getData();
        }
        CommunityOrder order = new CommunityOrder();
        BeanUtils.copyProperties(orderDto, order);
        order.setUserId(user.getUserId());
        order.setOrderStatus(OrderStatus.PUBLISHED.getStatus());
        order.setOrderSn(OrderSnUtil.getOrderSn(user.getUserId()));
        order.setLatLon(getLatlon(orderDto));
        LocalDateTime now = LocalDateTime.now();
        order.setCreateTime(now);
        order.setUpdateTime(now);
        return order;
    }

    @Override
    @Transactional
    public boolean cancelOrder(Long orderId) {
        CommunityOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new OrderOperateFailException("Order not found with id: " + orderId);
        }
        // 2. 验证用户所有权
        if (!order.getUserId().equals(StpUtil.getLoginIdAsLong())) {
            throw new OrderOperateFailException("User does not own this order");
        }

        String lockKey = ORDER_REDIS_LOCK + order.getId();
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            // 状态为未接单，则直接取消
            if (order.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
                return updateOrderStatus(order);
            }
            if (order.getOrderStatus() == OrderStatus.ACCEPTED.getStatus()) {
                String payStatus = getPayStatus(orderId);
                if (StringUtils.isNotBlank(payStatus)) {
                    throw new OrderOperateFailException("已被接单，无法取消");
                } else {
                    updateOrderStatus(order);
                    sendOrderCancelToKafka(order);
                }
            }
            throw new OrderOperateFailException("服务已开始，无法取消");
        } finally {
            lock.unlock();
        }
    }

    private void sendOrderCancelToKafka(CommunityOrder order) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("userId", order.getUserId());
        data.put("event_type", UserOrderNotifyEvent.orderCancel);
        if (producerService != null) {
            producerService.send(ORDER_KAFKA_NOTIFY_TOPIC, JSON.toJSONString(data));
        }
    }

    // TODO 调用支付模块
    private String getPayStatus(Long orderId) {
        return "";
    }

    private boolean updateOrderStatus(CommunityOrder order) {
        // 4. 更新状态
        order.setOrderStatus(OrderStatus.PUBLISHED.getStatus());
        order.setWorkerId(null);
        int updated = orderMapper.updateById(order); // 自动处理乐观锁版本号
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
    public boolean workerStartOrder(Long orderId) {
        CommunityOrder order = orderMapper.selectById(orderId);
        checkOrderCanOperateByWorker(orderId, order, OrderStatus.ACCEPTED.getStatus());
        order.setOrderStatus(OrderStatus.STARTED.getStatus());

        int update = orderMapper.updateById(order);
        if (update > 0) {
            String redisKey = ORDER_DETAIL_REDIS_PREFIX + orderId;
            redisService.deleteObject(redisKey);
        }
        return true;
    }

    @Override
    public boolean workerFinishOrder(Long orderId) {
        CommunityOrder order = orderMapper.selectById(orderId);
        checkOrderCanOperateByWorker(orderId, order, OrderStatus.STARTED.getStatus());
        order.setOrderStatus(OrderStatus.ENDED.getStatus());
        int update = orderMapper.updateById(order);
        if (update > 0) {
            String redisKey = ORDER_DETAIL_REDIS_PREFIX + orderId;
            redisService.deleteObject(redisKey);
        }
        return true;
    }

    private static void checkOrderCanOperateByWorker(Long orderId, CommunityOrder order, int status) {
        if (order == null) {
            throw new OrderOperateFailException("Order not found with id: " + orderId);
        }
        // 2. 验证用户所有权
        if (!order.getWorkerId().equals(StpUtil.getLoginIdAsLong())) {
            throw new OrderOperateFailException("Worker does not own this order");
        }

        // 3. 验证订单状态
        if (order.getOrderStatus() != status) {
            throw new OrderOperateFailException("Order cannot be cancelled in current state");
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
        OrderDetail orderDetail = redisService.getCacheObject(redisKey);
        if (orderDetail != null) {
            return orderDetail;
        }
        LambdaQueryWrapper<CommunityOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityOrder::getId, orderId);
        CommunityOrder order = orderMapper.selectOne(wrapper);
        // 只有publish的加入缓存
        if (order != null && orderDetail.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
            OrderDetail orderDetail1 =  getOrderDetail(order);
            redisService.setCacheObject(redisKey, orderDetail1);
            return orderDetail1;
        }
        throw new OrderOperateFailException("Order not found with id: " + orderId);
    }

    private OrderDetail getOrderDetail(CommunityOrder order) {
        User user = (User) userClient.getUserPublicProfile(order.getUserId()).getData();
        LambdaQueryWrapper<OrderTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderTag::getOrderId, order.getId());
        List<OrderTag> tagList = orderTagMapper.selectList(wrapper);
        return new OrderDetail(order, user.getUserName(),
                tagList.stream().map(OrderTag::getTagName).toList());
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
            order.setUserId(StpUtil.getLoginIdAsLong());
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
        communityOrder.setBroadcast(false);
        communityOrder.setBroadcast(true);
        int rows = orderMapper.insert(communityOrder);
        String key = String.format(RedisKeyConstants.ORDER_DETAIL_KEY_FORMAT, order.getId());
        redisService.setCacheObject(key, order);
        return rows != 0;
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
}
