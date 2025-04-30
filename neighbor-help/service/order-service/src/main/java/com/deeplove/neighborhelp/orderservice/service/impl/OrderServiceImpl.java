package com.deeplove.neighborhelp.orderservice.service.impl;

import ch.hsr.geohash.GeoHash;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.community.common.core.constant.RedisKeyConstants;
import com.deeplove.community.common.core.exceptionhandle.exceptions.OrderOperateFailException;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.community.common.core.service.KafkaProducerService;
import com.deeplove.community.common.core.type.Gender;
import com.deeplove.community.common.core.type.OrderStatus;
import com.deeplove.community.common.core.type.UserCreditNotifyEvent;
import com.deeplove.community.common.core.type.UserOrderNotifyEvent;
import com.deeplove.community.common.core.utils.NumberParseUtils;
import com.deeplove.neighborhelp.balanceService.interfaces.feignClient.WalletSysClient;
import com.deeplove.neighborhelp.comment.service.api.RemoteCommentService;
import com.deeplove.neighborhelp.comment.service.api.domain.Comment;
import com.deeplove.neighborhelp.creditscore.service.api.enmu.ChangeType;
import com.deeplove.neighborhelp.order.service.api.model.*;
import com.deeplove.neighborhelp.ordermatch.service.api.constant.OrderMatchConstant;
import com.deeplove.neighborhelp.orderservice.dto.DirectOrderDto;
import com.deeplove.neighborhelp.orderservice.mapper.*;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import com.deeplove.neighborhelp.orderservice.util.OrderSnUtil;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignClient.RemoteSkillService;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.ruoyi.common.core.domain.R;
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
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.deeplove.community.common.core.constant.KafkaTopicConstant.*;
import static com.deeplove.community.common.core.constant.RedisKeyConstants.*;
import static com.deeplove.community.common.core.response.ApiResponse.*;
import static com.deeplove.community.common.core.type.OrderStatus.isInCountState;
import static com.deeplove.neighborhelp.order.service.api.constant.OrderConstant.GEO_HASH_LENGTH;
import static com.deeplove.neighborhelp.order.service.api.constant.OrderConstant.ORDER_REDIS_LOCK;
import static com.deeplove.neighborhelp.ordermatch.service.api.constant.OrderMatchConstant.GEO_LEVEL_NUM;
import static com.deeplove.neighborhelp.ordermatch.service.api.constant.OrderMatchConstant.ORDER_MATCH_REDIS_GEO_PREFIX;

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

    @Autowired
    private KafkaProducerService producerService;

    @Autowired
    WorkerServiceEvidenceMapper workerServiceEvidenceMapper;

    @Autowired
    RemoteSkillService skillService;

    @Autowired
    OrderOldMapper orderOldMapper;

    @Autowired
    RemoteCommentService commentService;

    @Autowired
    WalletSysClient iWalletSysController;

//    @Autowired
//    IPaymentClient iPaymentClient;

    @Override
    public List<OrderDetail> getDirectOrderListByWorkerId(long workerId) {
        LambdaQueryWrapper<OrderSelect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderSelect::getWorkerId, workerId);
        List<OrderSelect> selectList = orderSelectMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(selectList)) {
            return new ArrayList<>();
        }
        return getOrderListByIdList(selectList.stream().map(OrderSelect::getOrderId).toList());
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
//todo线上放开                .ne(CommunityOrder::getUserId,StpUtil.getLoginIdAsLong());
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
    public Long addDirectOrder(DirectOrderDto orderDto) {
        if (orderDto == null || orderDto.getOrderDto() == null) {
            log.error("Invalid orderDto {}", JSON.toJSONString(orderDto));
            throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
        }
        if (CollectionUtils.isEmpty(orderDto.getWorkerIdList())) {
            throw new OrderOperateFailException(ORDER_DIRECT_WORKER_ERROR);
        }
        CommunityOrder order = createOrder(orderDto.getOrderDto());
        order.setBroadcast(false);
        if (orderMapper.insert(order) <= 0) {
            throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
        }
        addOrderSelect(orderDto, order);
        addOrderTag(orderDto.getOrderDto(), order);
        return order.getId();
    }

    private void addOrderTag(CommunityOrderDto orderDto, CommunityOrder order) {
        List<Long> skillIds = orderDto.getSkillIds().stream().map(Long::valueOf).collect(Collectors.toList());
        List<TagVo> tagVos = skillService.getSkillTags(skillIds).getData();
        if (CollectionUtils.isEmpty(tagVos)) {
            log.error("getSkillTags from skillIds is empty, {}", JSON.toJSONString(orderDto.getSkillIds()));
            return;
        }
        for (TagVo tagVo : tagVos) {
            int result = orderTagMapper.insert(OrderTag.builder()
                    .tagId(tagVo.getTagId())
                    .tagName(tagVo.getTagName())
                    .orderId(order.getId())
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
        long userId = StpUtil.getLoginIdAsLong();
        CommunityOrder order = new CommunityOrder();
        BeanUtils.copyProperties(orderDto, order);
        order.setUserId(userId);
        order.setOrderStatus(OrderStatus.PUBLISHED.getStatus());
        order.setOrderSn(OrderSnUtil.getOrderSn(userId));
        order.setLatLon(getLatlon(orderDto));
        return order;
    }

    @Override
    @Transactional
    public Boolean cancelOrder(Long orderId) {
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
                //todo 取消订单需要补充邻工免违约金费用逻辑
                String payStatus = getPayStatus(orderId);
                if (StringUtils.isNotBlank(payStatus)) {
                    sendCreditMsg(order, StpUtil.getLoginIdAsLong(), ChangeType.ORDER_CANCEL);
                    throw new OrderOperateFailException(ORDER_ACCEPTED);
                } else {
                    updateOrderStatus(order);
                    sendOrderMsg(order, UserOrderNotifyEvent.orderCancel);
                }
                return true;
            }
            throw new OrderOperateFailException(ApiResponse.ORDER_STARTED);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    // TODO 调用支付模块
    private String getPayStatus(Long orderId) throws Exception {
//        R<PayStatusEnum> payStatusEnumR = iPaymentClient.queryOrder(String.valueOf(orderId));
//        if (Constants.SUCCESS.equals(payStatusEnumR.getCode())) {
//            PayStatusEnum payStatusEnum = payStatusEnumR.getData();
//            if("SUCCESS".equals(payStatusEnum.getCode())){
//                return "SUCCESS";
//            }else {
//                return "";
//            }
//        }else {
        return "";
//        }
    }

    private Boolean updateOrderStatus(CommunityOrder order) {
        // 4. 更新状态
        order.setOrderStatus(OrderStatus.CANCELED.getStatus());
        order.setCanceledTime(LocalDateTime.now());
        order.setWorkerId(null);
        int updated = orderMapper.updateById(order); // 自动处理乐观锁版本号
        redisService.deleteObject(ORDER_DETAIL_KEY + order.getId());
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
    public Boolean workerStartOrder(Long orderId, WorkerStartInfo workerStartInfo) {
        String lockKey = ORDER_REDIS_LOCK + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            CommunityOrder order = orderMapper.selectById(orderId);
            checkOrderCanOperateByWorker(orderId, order, OrderStatus.ACCEPTED.getStatus());
            order.setOrderStatus(OrderStatus.STARTED.getStatus());
            order.setStartTime(LocalDateTime.now());
            int update = orderMapper.updateById(order);
            if (update > 0) {
                String redisKey = ORDER_DETAIL_KEY + orderId;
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
    public Boolean workerEndOrder(Long orderId, WorkerFinishInfo workerFinishInfo) {
        // 1 修改订单为完成
        String lockKey = ORDER_REDIS_LOCK + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            CommunityOrder order = orderMapper.selectById(orderId);
            checkOrderCanOperateByWorker(orderId, order, OrderStatus.STARTED.getStatus());
            order.setOrderStatus(OrderStatus.ENDED.getStatus());
            order.setVoluntary(workerFinishInfo.getType() == WorkerFinishInfo.WorkFinishType.voluntary.getValue());
            order.setEndTime(LocalDateTime.now());
            int update = orderMapper.updateById(order);
            if (update > 0) {
                String orderDetailKey = ORDER_DETAIL_KEY + orderId;
                redisService.deleteObject(orderDetailKey);
                long workerId = StpUtil.getLoginIdAsLong();
                String workOrderKey = WORKER_ORDER_KEY + workerId;
                //刷新邻工已接单的订单id缓存。已完成订单后从集合中移除并刷新
                Set<Long> orderIdSet = redisService.getCacheSet(workOrderKey);
                if (orderIdSet != null) {
                    orderIdSet.removeIf(id -> Objects.equals(id, orderId));
                    redisService.setCacheSet(workOrderKey, orderIdSet);
                }
            } else {
                throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
            }
        } finally {
            lock.unlock();
        }
        try {
            finishHandle(orderId, workerFinishInfo);
        } catch (Exception e) {
            log.error("post worker finish handle error", e);
        }
        return true;
    }

    private void finishHandle(Long orderId, WorkerFinishInfo workerFinishInfo) {
        long userId = getUserId();
        // 2 增加用户的skill
        List<OrderTag> tagList = getOrderTagListByOrder(orderId);
        addSkill(tagList.stream().map(OrderTag::getTagId).collect(Collectors.toSet()), userId);
        CommunityOrder order = orderMapper.selectById(orderId);
        // 3 发送kafka消息
        if (workerFinishInfo.getType() == WorkerFinishInfo.WorkFinishType.voluntary.getValue()) {
            sendCharityScoreMsg(order, userId);
        }
        //4-26，无论是否志愿服务，都增加信誉积分，不需要else分支
        sendCreditMsg(order, userId, ChangeType.ORDER_COMPLETE);
        sendOrderMsg(order, UserOrderNotifyEvent.orderFinish);
    }

    private static long getUserId() {
        long userId = StpUtil.getLoginIdAsLong();
        if (userId <= 0) {
            throw new OrderOperateFailException(USER_NOT_FOUND);
        }
        return userId;
    }

    private UserProfileVo getUserProfile() {
        UserProfileVo userProfileVo = userClient.getUserPublicProfile(StpUtil.getLoginIdAsLong()).getData();
        if (userProfileVo == null) {
            throw new OrderOperateFailException(USER_NOT_FOUND);
        }
        return userProfileVo;
    }

    private void sendCreditMsg(CommunityOrder order, long userId, ChangeType changeType) {
        //Todo:修改积分的规则待定
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("userId", userId);
        data.put("score", order.getPrice() / 10);
        data.put("change_type", changeType);
        if (producerService != null) {
            producerService.send(USER_CREDIT_NOTIFY_TOPIC, JSON.toJSONString(data));
        }
    }

    private void sendCharityScoreMsg(CommunityOrder order, long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("userId", userId);
        data.put("score", order.getPrice() / 10);
        data.put("change_type", UserCreditNotifyEvent.add);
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

    private void addSkill(Set<Long> tagIds, long userId) {
        R<Boolean> result = skillService.appendSkillById(userId, tagIds);
        if (result == null || result.getData() == null || !result.getData()) {
            throw new OrderOperateFailException(CREATE_SKILL_FAILED);
        }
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

        // Geohash编码字符的长度（最大为12）
        GeoHash geoHash = GeoHash.withCharacterPrecision(lat, lon, GEO_HASH_LENGTH);
        return geoHash.toBase32();
    }

    private OrderDetail getOrderDetail(Long orderId) {
        // 1 优先从缓存查询
        String redisKey = ORDER_DETAIL_KEY + orderId;
        OrderDetail orderDetail = redisService.getCacheObject(redisKey, OrderDetail.class);
        if (orderDetail != null) {
            return orderDetail;
        }
        BaseCommunityOrder order = getAllCommunityOrder(orderId);
        OrderDetail orderDetail1 = getOrderDetail(order);
        // 只有publish的加入缓存
        if (order.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
            redisService.setCacheObject(redisKey, orderDetail1);
        }
        return orderDetail1;
    }

    private OrderDetail getOrderDetail(BaseCommunityOrder order) {
        UserProfileVo user = getUserProfile();
        LambdaQueryWrapper<OrderTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderTag::getOrderId, order.getId());
        List<OrderTag> tagList = orderTagMapper.selectList(wrapper);
        OrderDetail orderDetail = new OrderDetail(order, user,
                tagList.stream().map(OrderTag::getTagName).toList());
        // 定向订单需要获取待接单的worker
        if (order.getBroadcast() != null && !order.getBroadcast()) {
            LambdaQueryWrapper<OrderSelect> queryAllWorker = new LambdaQueryWrapper<>();
            queryAllWorker.eq(OrderSelect::getOrderId, order.getId());
            List<OrderSelect> orderSelectList = orderSelectMapper.selectList(queryAllWorker);
            orderDetail.setWorkerIdList(orderSelectList.stream().map(OrderSelect::getWorkerId).map(String::valueOf).collect(Collectors.toList()));
        }
        return orderDetail;
    }

    private static boolean isDev() {
        return SpringUtils.getBean(Environment.class).getActiveProfiles()[0].equals("dev");
    }

    @Override
    public OrderStatusStats getOrderStatusStats() {
        long userId = getUserId();
        OrderStatusStats stats = orderMapper.selectOrderStatusStats(userId);
        if (stats == null) {
            return new OrderStatusStats();
        }
        return stats;
    }


    @Override
    public OrderStatusStats getOrderStatusStatsWorker() {
        long userId = getUserId();
        OrderStatusStats stats = orderMapper.selectOrderStatusStatsForWorker(userId);
        if (stats == null) {
            return new OrderStatusStats();
        }
        return stats;
    }

    @Override
    @Transactional
    public Boolean updateOrderDetailWorker(Long orderId, CommunityOrder order) {
        Long workerId = getUserId();
        CommunityOrder dbOrder = orderMapper.selectById(orderId);
        if (dbOrder == null || !Objects.equals(dbOrder.getWorkerId(), workerId)) {
            throw new OrderOperateFailException(ORDER_OWNERROR);
        }
        if (dbOrder.getOrderStatus() != OrderStatus.ACCEPTED.getStatus()) {
            throw new OrderOperateFailException(ORDER_STATUS_ERROR);
        }
        CommunityOrder communityOrderUpdate = new CommunityOrder();
        communityOrderUpdate.setId(orderId);
        communityOrderUpdate.setPenalty(order.getPenalty());

        String lockKey = ORDER_REDIS_LOCK + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            return orderMapper.updateById(communityOrderUpdate) > 0;
        } finally {
            lock.unlock();
        }
    }

    @Override
    @Transactional
    public Boolean userFinishOrder(Long id) {
        // 1 修改订单为完成
        String lockKey = ORDER_REDIS_LOCK + id;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            CommunityOrder order = orderMapper.selectById(id);
            checkOrderCanOperateByWorker(id, order, OrderStatus.ENDED.getStatus());
            order.setOrderStatus(OrderStatus.FINISHED.getStatus());
            order.setFinishedTime(LocalDateTime.now());
            orderMapper.updateById(order);
            //用户支付完成修改订单后修改邻工钱包余额
            Long price = Long.valueOf(order.getPrice());
            if (order.getPenalty()) {
                price = (long) (price * 1.1);
            }
            iWalletSysController.orderTransToWallet(order.getWorkerId(), price);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    @Transactional
    public Boolean updateOrderDetail(Long orderId, CommunityOrder order) {
        CommunityOrder communityOrder = orderMapper.selectById(orderId);
        checkUpdateOrder(communityOrder);
        RLock rLock = redissonClient.getLock(ORDER_REDIS_LOCK + orderId);
        try {
            rLock.lock();
            order.setId(communityOrder.getId());
            int rows = orderMapper.updateById(order);
            if (rows == 0) {
                throw new ConcurrentModificationException("updateOrderDetail error");
            }
            String key = String.format(RedisKeyConstants.ORDER_DETAIL_KEY_FORMAT, orderId);
            if (communityOrder.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
                redisService.setCacheObject(key, getOrderDetail(orderMapper.selectById(orderId)));
            } else {
                redisService.deleteObject(key);
            }
        } finally {
            rLock.unlock();
        }
        return true;
    }

    private void checkUpdateOrder(BaseCommunityOrder communityOrder) {
        if (communityOrder == null) {
            throw new OrderOperateFailException(ORDER_NOTFOUND);
        }
        if (getUserId() != communityOrder.getUserId()) {
            throw new OrderOperateFailException(ORDER_OWNERROR);
        }
        //2025/4/23 订单状态为已接单且违约状态为true，即已经违约过一次时，不允许修改 --zy
        if (OrderStatus.ACCEPTED.getStatus() == (communityOrder.getOrderStatus()) && communityOrder.getPenalty()) {
            throw new OrderOperateFailException(ORDER_STATUS_ERROR);
        }
    }

    @Override
    @Transactional
    public Long createBroadcastOrder(CommunityOrderDto order) {
        CommunityOrder communityOrder = createOrder(order);
        communityOrder.setBroadcast(true);
        int rows = orderMapper.insert(communityOrder);
        if (rows <= 0) {
            throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
        }
        addOrderTag(order, communityOrder);
        String key = String.format(RedisKeyConstants.ORDER_DETAIL_KEY_FORMAT, communityOrder.getId());
        //原本缓存的是入参的dto对象，导致缓存中的order对象为dto对象，前端无法获取到orderId。修改为communityOrder实体类对象。--4/25修改，zy
        OrderDetail orderDetail1 = getOrderDetail(communityOrder);
        redisService.setCacheObject(key, orderDetail1);
        refreshGroHashRedis(communityOrder);
        return communityOrder.getId();
    }

    /**
     * 根据geohash前缀刷新redis中geo_orders缓存
     *
     * @param communityOrder
     */
    private void refreshGroHashRedis(CommunityOrder communityOrder) {
        String latLon = communityOrder.getLatLon();
        String prefix1 = latLon.substring(0, GEO_LEVEL_NUM - 1);
        String prefix2 = latLon.substring(0, GEO_LEVEL_NUM - 2);
        String prefix3 = latLon.substring(0, GEO_LEVEL_NUM - 3);
        Set<Long> orderIdList1 = redisService.getCacheSet(ORDER_MATCH_REDIS_GEO_PREFIX + prefix1);
        Set<Long> orderIdList2 = redisService.getCacheSet(ORDER_MATCH_REDIS_GEO_PREFIX + prefix2);
        Set<Long> orderIdList3 = redisService.getCacheSet(ORDER_MATCH_REDIS_GEO_PREFIX + prefix3);
        if (orderIdList1 == null || !orderIdList1.contains(communityOrder.getId())) {
            orderIdList1.add(communityOrder.getId());
            redisService.setCacheSet(ORDER_MATCH_REDIS_GEO_PREFIX + prefix1, orderIdList1);
        }
        if (orderIdList2 == null || !orderIdList2.contains(communityOrder.getId())) {
            orderIdList2.add(communityOrder.getId());
            redisService.setCacheSet(ORDER_MATCH_REDIS_GEO_PREFIX + prefix2, orderIdList2);
        }
        if (orderIdList3 == null || !orderIdList3.contains(communityOrder.getId())) {
            orderIdList3.add(communityOrder.getId());
            redisService.setCacheSet(ORDER_MATCH_REDIS_GEO_PREFIX + prefix3, orderIdList3);
        }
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
        if (workerId == null || workerId <= 0) {
            throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
        }
        // 1 从缓存读取
        String redisKey = WORKER_ORDER_CHECK + workerId;
        List<DelayOrderDetail> delayOrderList = redisService.getCacheList(redisKey);
        if (!CollectionUtils.isEmpty(delayOrderList)) {
            return delayOrderList;
        }
        // 2 查询数据库
        List<CommunityOrder> orderList = getWorkerUnfinishedOrder(workerId);
        if (CollectionUtils.isEmpty(orderList)) {
            return new ArrayList<>();
        } else {
            orderList.removeIf(OrderServiceImpl::isNotDelay);
            if (CollectionUtils.isEmpty(orderList)) {
                return new ArrayList<>();
            }
            List<DelayOrderDetail> delayOrderDetailList = orderList.stream().map(this::getDelayOrderDetail).toList();
            redisService.setCacheObject(redisKey, delayOrderDetailList);
            return delayOrderDetailList;
        }
    }

    private List<CommunityOrder> getWorkerUnfinishedOrder(Long workerId) {
        LambdaQueryWrapper<CommunityOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CommunityOrder::getWorkerId, workerId);
        //String workOrderKey = WORKER_ORDER_KEY + user;
        //redisService.setCacheObject(workOrderKey, orderIdSet);订单id集合
        //使用缓存查出id后根据id索引作为条件查询是否更快
        queryWrapper.in(CommunityOrder::getOrderStatus, OrderStatus.STARTED.getStatus(), OrderStatus.ACCEPTED.getStatus());
        return orderMapper.selectList(queryWrapper);
    }

    @Override
    public Boolean acceptOrder(Long id) {
        CommunityOrder communityOrder = orderMapper.selectById(id);
        UserProfileVo user = getUserProfile();
        // 校验订单
        checkOrderAccept(id, communityOrder, user);
        String lockKey = ORDER_REDIS_LOCK + id;
        RLock lock = redissonClient.getLock(lockKey);

        // 用户当前已接的订单
        Set<Long> orderIdSet = getAcceptedOrder(user.getUserId());
        if (orderIdSet == null) {
            orderIdSet = new HashSet<>();
        }
        // 判断是否存在订单时间冲突
        if (orderIdSet.stream().anyMatch(orderId -> !timeNotConflict(orderId, communityOrder))) {
            throw new OrderOperateFailException(ORDER_ACCEPT_TIME_ERROR);
        }

        try {
            if (!lock.tryLock(3, TimeUnit.SECONDS)) {
                throw new OrderOperateFailException(ORDER_ACCEPT_GENDER_ERROR);
            }
            if (communityOrder.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
                communityOrder.setOrderStatus(OrderStatus.ACCEPTED.getStatus());
                communityOrder.setAcceptedTime(LocalDateTime.now());
                communityOrder.setWorkerId(user.getUserId());
                int result = orderMapper.updateById(communityOrder);
                if (result != 1) {
                    throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
                }
                // 刷新redis
                String workOrderKey = WORKER_ORDER_KEY + user;
                orderIdSet.add(communityOrder.getId());
                redisService.setCacheObject(workOrderKey, orderIdSet);
                redisService.deleteObject(ORDER_DETAIL_KEY + communityOrder.getId());
                return true;
            }

        } catch (InterruptedException e) {
            throw new OrderOperateFailException(ORDER_ACCEPT_GENDER_ERROR);
        } finally {
            lock.unlock();
        }

        throw new OrderOperateFailException(ORDER_ACCEPTED);
    }

    @Override
    @Transactional
    public Boolean rejectOrder(Long id) {
        CommunityOrder communityOrder = orderMapper.selectById(id);
        // 校验订单
        checkRejectOrder(communityOrder);
        // 修改状态
        updateOrderSelect(id);
        // 判断是否所有worker都已拒绝
        updateOrderIfAllReject(id, communityOrder);
        return true;
    }

    @Override
    public Boolean hasUnfinishedOrder() {
        return !CollectionUtils.isEmpty(getWorkerUnfinishedOrder(getUserId()));
    }

    @Override
    @Transactional
    public Boolean deleteOrder(Long id) {
        if (id <= 0) {
            throw new OrderOperateFailException(ORDER_NOTFOUND);
        }
        BaseCommunityOrder communityOrder = getAllCommunityOrder(id);
        checkUpdateOrder(communityOrder);
        // 仅处于完成状态的订单可以删除
        if (communityOrder.getOrderStatus() != OrderStatus.ENDED.getStatus()) {
            throw new OrderOperateFailException(ORDER_STATUS_ERROR);
        }
        if (orderMapper.deleteById(id) <= 0 && orderOldMapper.deleteById(id) <= 0) {
            throw new OrderOperateFailException(ORDER_OPERATE_ERROR);
        }
        orderTagMapper.delete(new LambdaQueryWrapper<OrderTag>().eq(OrderTag::getOrderId, id));
        orderSelectMapper.delete(new LambdaQueryWrapper<OrderSelect>().eq(OrderSelect::getOrderId, id));
        return true;
    }

    private BaseCommunityOrder getAllCommunityOrder(Long id) {
        CommunityOrder communityOrder = orderMapper.selectById(id);
        if (communityOrder == null) {
            return orderOldMapper.selectById(id);
        }

        return communityOrder;
    }

    @Override
    public Long getOrderCount(Integer status) {
        long userId = getUserId();
        if (status != null && !isInCountState(status)) {
            return 0L;
        }
        LambdaQueryWrapper<CommunityOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CommunityOrder::getUserId, userId);
        queryWrapper.eq(CommunityOrder::getOrderStatus, status);
        long order = orderMapper.selectCount(queryWrapper);

        LambdaQueryWrapper<CommunityOrderOld> queryWrapperOld = new LambdaQueryWrapper<>();
        queryWrapperOld.eq(CommunityOrderOld::getUserId, userId);
        queryWrapperOld.eq(CommunityOrderOld::getOrderStatus, status);
        long orderOld = orderOldMapper.selectCount(queryWrapperOld);
        return order + orderOld;
    }

    @Override
    public List<OrderCommentVo> getOrderComment(Boolean comment) {
        List<BaseCommunityOrder> finishedOrders = getFinishedOrder(comment);
        if (CollectionUtils.isEmpty(finishedOrders)) {
            return Collections.emptyList();
        }

        return finishedOrders.stream().map(communityOrder -> createOrderComment(communityOrder))
                .toList();
    }

    @Override
    public Long getUnReceiveOrderCountByWorkerId() {
        LambdaQueryWrapper<OrderSelect> queryOrderCount = new LambdaQueryWrapper<>();
        queryOrderCount.eq(OrderSelect::getWorkerId, StpUtil.getLoginIdAsLong()).isNull(OrderSelect::getAccepted);
        return orderSelectMapper.selectCount(queryOrderCount);
    }

    @Override
    public List<CommunityOrder> getUnReceiveOrderListByWorkerId() {
        LambdaQueryWrapper<OrderSelect> orderSelectWrapper = new LambdaQueryWrapper<>();
        orderSelectWrapper.select(OrderSelect::getOrderId).eq(OrderSelect::getWorkerId, StpUtil.getLoginIdAsLong()).isNull(OrderSelect::getAccepted);
        List<Long> orderIdList = orderSelectMapper.selectObjs(orderSelectWrapper);
        if (orderIdList.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<CommunityOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(CommunityOrder::getId, orderIdList).eq(CommunityOrder::getOrderStatus, OrderStatus.PUBLISHED.getStatus());
        queryWrapper.orderByDesc(CommunityOrder::getUpdateTime);
        List<CommunityOrder> communityOrders = orderMapper.selectList(queryWrapper);
        List<Long> userIdList = communityOrders.stream().map(CommunityOrder::getUserId).toList();
        List<UserInfoByIdVo> userInfoList = userClient.getUserListByIds(userIdList).getData();
        Map<Long, UserInfoByIdVo> userInfoMap = userInfoList.stream().collect(Collectors.toMap(UserInfoByIdVo::getUserId, Function.identity()));
        for (CommunityOrder communityOrder : communityOrders) {
            communityOrder.setUserName(userInfoMap.get(communityOrder.getUserId()).getRealName());
            communityOrder.setUserAvatar(userInfoMap.get(communityOrder.getUserId()).getAvatar());
            communityOrder.setOrderPrice(communityOrder.getPrice());
        }
        return communityOrders;
    }


    private OrderCommentVo createOrderComment(BaseCommunityOrder communityOrder) {
        long workerId = communityOrder.getWorkerId();
        UserProfileVo userProfileVo = userClient.getUserPublicProfile(workerId).getData();
        if (userProfileVo == null) {
            throw new OrderOperateFailException(USER_NOT_FOUND);
        }
        OrderCommentVo orderCommentVo = OrderCommentVo.builder()
                .orderId(communityOrder.getId())
                .orderStatus(communityOrder.getOrderStatus())
                .geoHash(communityOrder.getLatLon())
                .tagNames(getUserTagNames(workerId))
                .avatar(userProfileVo.getAvatar())
                .workerId(workerId)
                .workerName(userProfileVo.getRealName())
                .comment(communityOrder.getCommented())
                .build();
        if (communityOrder.getCommented()) {
            Comment comment = commentService.getCommentByOrderId(workerId, communityOrder.getId()).getData();
            if (comment != null) {
                orderCommentVo.setCommentDetail(comment.getDescription());
                orderCommentVo.setCostEffectiveScore(comment.getCostEffectiveScore());
                orderCommentVo.setEfficiencyScore(comment.getEfficiencyScore());
                orderCommentVo.setQualityScore(comment.getQualityScore());
            }
        }

        return orderCommentVo;
    }

    private List<String> getUserTagNames(long workerId) {
        List<TagVo> tagVos = skillService.getSkillsByUserId(workerId).getData();
        if (CollectionUtils.isEmpty(tagVos)) {
            return Collections.emptyList();
        }
        return tagVos.stream().map(TagVo::getTagName).collect(Collectors.toList());
    }

    private List<BaseCommunityOrder> getFinishedOrder(Boolean comment) {
        LambdaQueryWrapper<CommunityOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CommunityOrder::getUserId, getUserId());
        queryWrapper.eq(CommunityOrder::getOrderStatus, OrderStatus.FINISHED.getStatus());
        queryWrapper.eq(CommunityOrder::getCommented, comment);
        queryWrapper.orderByDesc(CommunityOrder::getEndTime);
        List<CommunityOrder> communityOrders = orderMapper.selectList(queryWrapper);
        List<BaseCommunityOrder> result = new ArrayList<>(communityOrders);
        LambdaQueryWrapper<CommunityOrderOld> queryWrapperOld = new LambdaQueryWrapper<>();
        queryWrapperOld.eq(CommunityOrderOld::getUserId, getUserId());
        queryWrapperOld.eq(CommunityOrderOld::getOrderStatus, OrderStatus.FINISHED.getStatus());
        queryWrapperOld.eq(CommunityOrderOld::getCommented, comment);
        queryWrapperOld.orderByDesc(CommunityOrderOld::getEndTime);
        List<CommunityOrderOld> communityOrderOlds = orderOldMapper.selectList(queryWrapperOld);
        result.addAll(communityOrderOlds);
        return result;
    }

    private void updateOrderIfAllReject(Long id, CommunityOrder communityOrder) {
        LambdaQueryWrapper<OrderSelect> queryAllWorker = new LambdaQueryWrapper<>();
        queryAllWorker.eq(OrderSelect::getOrderId, id);
        queryAllWorker.ne(OrderSelect::getAccepted, 0);
        long remainWork = orderSelectMapper.selectCount(queryAllWorker);
        if (remainWork <= 0) {
            log.info("all Reject order id:{}", id);
            communityOrder.setBroadcast(true);
            orderMapper.updateById(communityOrder);
            //定向转广播之后应该是在redis缓存，而不是删除。定向单在redis里不会缓存，这里是不是写错了?
            redisService.deleteObject(ORDER_DETAIL_KEY + communityOrder.getId());
            sendOrderMsg(communityOrder, UserOrderNotifyEvent.orderReject);
        }
    }

    private void updateOrderSelect(Long id) {
        LambdaQueryWrapper<OrderSelect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderSelect::getOrderId, id);
        queryWrapper.eq(OrderSelect::getWorkerId, StpUtil.getLoginIdAsLong());
        OrderSelect orderSelect = orderSelectMapper.selectOne(queryWrapper);
        if (orderSelect == null) {
            throw new OrderOperateFailException(ORDER_DIRECT_OPERATE_ERROR);
        }
        orderSelect.setAccepted(0);
        orderSelectMapper.updateById(orderSelect);
    }

    private static void checkRejectOrder(CommunityOrder communityOrder) {
        if (communityOrder == null) {
            throw new OrderOperateFailException(ORDER_NOTFOUND);
        }
        if (communityOrder.getOrderStatus() != OrderStatus.PUBLISHED.getStatus()) {
            throw new OrderOperateFailException(ORDER_STATUS_ERROR);
        }
    }

    private boolean timeNotConflict(Long orderId, CommunityOrder communityOrder) {
        OrderDetail orderDetail = getOrderDetail(orderId);
        LocalDateTime startTime = orderDetail.getStartTime() == null ? orderDetail.getExpectStartTime() :
                orderDetail.getStartTime();
        LocalDateTime endTime = startTime.plusMinutes(orderDetail.getExpectDuration());
        LocalDateTime newOrderStart = communityOrder.getExpectStartTime();
        LocalDateTime newOrderEnd = newOrderStart.plusMinutes(communityOrder.getExpectDuration());
        return newOrderStart.isAfter(endTime) || newOrderEnd.isBefore(startTime);
    }

    private Set<Long> getAcceptedOrder(Long user) {
        // 优先从redis获取
        String workOrderKey = WORKER_ORDER_KEY + user;
        Set<Long> orderIdSet = redisService.getCacheSet(workOrderKey);
        if (!CollectionUtils.isEmpty(orderIdSet)) {
            return orderIdSet;
        }
        // 缓存没有，从数据库查一遍，兼容redis数据可能没刷的场景
        List<CommunityOrder> orderList = getWorkerUnfinishedOrder(user);
        if (CollectionUtils.isEmpty(orderList)) {
            return new HashSet<>();
        } else {
            return orderList.stream().map(CommunityOrder::getId).collect(Collectors.toSet());
        }
    }

    private void checkOrderAccept(Long id, CommunityOrder communityOrder, UserProfileVo user) {
        if (communityOrder == null) {
            throw new OrderOperateFailException(ORDER_NOTFOUND);
        }
        if (communityOrder.getOrderStatus() != OrderStatus.PUBLISHED.getStatus()) {
            throw new OrderOperateFailException(ORDER_ACCEPTED);
        }
        if (communityOrder.getBroadcast() != null && !communityOrder.getBroadcast()) {
            LambdaQueryWrapper<OrderSelect> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OrderSelect::getOrderId, id);
            OrderSelect orderSelect = orderSelectMapper.selectOne(wrapper);
            if (orderSelect == null || !Objects.equals(orderSelect.getWorkerId(), user.getUserId())) {
                throw new OrderOperateFailException(ORDER_DIRECT_OPERATE_ERROR);
            }
        }
        if (communityOrder.getPreferGender() != Gender.none &&
                communityOrder.getPreferGender().getValue() != NumberParseUtils.parseInt(user.getSex())) {
            throw new OrderOperateFailException(ORDER_ACCEPT_GENDER_ERROR);
        }
    }

    private DelayOrderDetail getDelayOrderDetail(CommunityOrder communityOrder) {
        List<OrderTag> orderTagList = getOrderTagListByOrder(communityOrder.getId());
        return DelayOrderDetail.builder()
                .id(communityOrder.getId())
                .orderSn(communityOrder.getOrderSn())
                .startTime(communityOrder.getStartTime())
                .tags(orderTagList.stream().map(OrderTag::getTagName).collect(Collectors.toList()))
                .build();
    }

    private static boolean isNotDelay(CommunityOrder order) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime acceptedTime = order.getAcceptedTime();//应该是预计开始时间加上预计时长才是超时结算时间点getExpectStartTime
        LocalDateTime expectEndTime = acceptedTime.plusMinutes(order.getExpectDuration());
        return expectEndTime.isBefore(now);//最后返回的结果是true，说明已超时，应该使用isAfter
    }


    private List<OrderDetail> getOrderDetails(CommunityOrder communityOrder) {
        LambdaQueryWrapper<CommunityOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.setEntity(communityOrder);
        queryWrapper.orderByDesc(CommunityOrder::getUpdateTime);
        List<BaseCommunityOrder> orders = new ArrayList<>(orderMapper.selectList(queryWrapper));

        CommunityOrderOld communityOrderOld = new CommunityOrderOld();
        BeanUtils.copyProperties(communityOrderOld, communityOrder);
        LambdaQueryWrapper<CommunityOrderOld> queryWrapperOld = new LambdaQueryWrapper<>();
        queryWrapperOld.setEntity(communityOrderOld);
        queryWrapperOld.orderByDesc(CommunityOrderOld::getUpdateTime);
        List<CommunityOrderOld> ordersOld = orderOldMapper.selectList(queryWrapperOld);
        orders.addAll(ordersOld);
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
    public Boolean workerCancelOrder(Long orderId) {
        CommunityOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new OrderOperateFailException(ORDER_NOTFOUND);
        }
        // 2. 验证用户所有权
        if (order.getWorkerId() != null && !order.getWorkerId().equals(getUserId())) {
            throw new OrderOperateFailException(ORDER_OWNERROR);
        }
        String lockKey = ORDER_REDIS_LOCK + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            //更新订单信息
            order.setOrderStatus(OrderStatus.PUBLISHED.getStatus());
            order.setAcceptedTime(null);
            order.setWorkerId(null);
            orderMapper.updateById(order);
            //获取order_detail 存入redis
            String redisKey = ORDER_DETAIL_KEY + orderId;
            OrderDetail orderDetail = getOrderDetail(order);
            if (order.getOrderStatus() == OrderStatus.PUBLISHED.getStatus()) {
                redisService.setCacheObject(redisKey, orderDetail);
            }
            //发送减少邻工信誉积分的消息到kafka
            sendCreditMsg(order, StpUtil.getLoginIdAsLong(), ChangeType.ORDER_CANCEL);
            //发送取消订单的消息到kafka
            sendOrderMsg(order, UserOrderNotifyEvent.orderCancel);

        } finally {
            //释放订单分布式锁
            lock.unlock();
        }
        return true;
    }


}
