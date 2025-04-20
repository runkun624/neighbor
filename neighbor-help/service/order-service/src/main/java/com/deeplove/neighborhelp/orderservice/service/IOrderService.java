package com.deeplove.neighborhelp.orderservice.service;

import com.deeplove.neighborhelp.order.service.api.model.*;
import com.deeplove.neighborhelp.ordermatch.service.api.model.WorkerVo;
import com.deeplove.neighborhelp.orderservice.dto.DirectOrderDto;

import java.util.List;

public interface IOrderService {
    /**
     * 根据workerid 获取分配的定向订单
     * 先不包含过滤
     *
     * @param workerId
     * @return
     */
    List<OrderDetail> getDirectOrderListByWorkerId(long workerId);

    /**
     * 获取附近订单，根据距离排序，不需要分页
     *
     * @param centGeoHash geohash
     * @param level 级别，0~3
     * @return 附近的订单
     */
    List<OrderDetail> getNearbyOrderList(String centGeoHash, int level);

    /**
     * 根据订单id获取订单detail，优先查缓存
     *
     * @param orderIdList idList
     * @return detail list
     */
    List<OrderDetail> getOrderListByIdList(List<Long> orderIdList);

    /**
     * 创建定向订单
     *
     * @param orderDto
     * @return
     */
    Long addDirectOrder(DirectOrderDto orderDto);

    /**
     * 取消订单
     *
     * @param id 订单编号
     * @return
     */
    Boolean cancelOrder(Long id);

    /**
     * 邻工查看订单详情
     *
     * @param id 订单编号
     * @return
     */
    OrderDetail getOrderDetailForWorker(Long id);

    /**
     *
     * 邻工开始订单
     * @param id 订单编号
     * @param workerStartInfo 开始输入信息
     * @return
     */
    Boolean workerStartOrder(Long id, WorkerStartInfo workerStartInfo);

    /**
     * 邻工完成订单
     *
     * @param id
     * @param workerFinishInfo
     * @return
     */
    Boolean workerEndOrder(Long id, WorkerFinishInfo workerFinishInfo);

    /**
     * 获取订单统计信息
     *
     * @return
     */
    OrderStatusStats getOrderStatusStats();

    Boolean updateOrderDetail(Long orderId, CommunityOrder order);

    Long createBroadcastOrder(CommunityOrderDto order);

    List<OrderTag> getOrderTagListByOrder(Long id);

    Boolean updateTagToOrder(Long id, List<OrderTag> orderTagList);

    List<OrderDetail> getOrderListForWorker(OrderDetail orderDetail);

    List<OrderDetail> getOrderListForUser(CommunityOrder order);

    Boolean workerCancelOrder(Long orderId);

    List<DelayOrderDetail> getDelayOrderList(Long workerId);

    /**
     * 邻工接单
     *
     * @param id 订单id
     * @return
     */
    Boolean acceptOrder(Long id);

    Boolean rejectOrder(Long id);

    Boolean hasUnfinishedOrder();

    Boolean deleteOrder(Long id);

    Long getOrderCount(Integer status);

    List<OrderCommentVo> getOrderComment(Boolean comment);

    Long getUnReceiveOrderCountByWorkerId();

    List<CommunityOrder> getUnReceiveOrderListByWorkerId();

    OrderStatusStats getOrderStatusStatsWorker();

    Boolean updateOrderDetailWorker(Long orderId, CommunityOrder order);

    Boolean userFinishOrder(Long id);
}
