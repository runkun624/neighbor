package com.deeplove.neighborhelp.orderservice.service;

import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrderDto;
import com.deeplove.neighborhelp.order.service.api.model.DelayOrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderTag;
import com.deeplove.neighborhelp.order.service.api.model.WorkerFinishInfo;
import com.deeplove.neighborhelp.order.service.api.model.WorkerStartInfo;
import com.deeplove.neighborhelp.orderservice.dto.DirectOrderDto;
import com.deeplove.neighborhelp.order.service.api.model.OrderStatusStats;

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
    boolean addDirectOrder(DirectOrderDto orderDto);

    boolean cancelOrder(Long id);

    OrderDetail getOrderDetailForWorker(Long id);

    boolean workerStartOrder(Long id, WorkerStartInfo workerStartInfo);

    boolean workerFinishOrder(Long id, WorkerFinishInfo workerFinishInfo);

    /**
     * 获取订单统计信息
     *
     * @return
     */
    OrderStatusStats getOrderStatusStats();

    Boolean updateOrderDetail(Long orderId, CommunityOrder order);

    Boolean createBroadcastOrder(CommunityOrderDto order);

    List<OrderTag> getOrderTagListByOrder(Long id);

    Boolean updateTagToOrder(Long id, List<OrderTag> orderTagList);

    List<OrderDetail> getOrderListForWorker(OrderDetail orderDetail);

    List<OrderDetail> getOrderListForUser(CommunityOrder order);

    public boolean workerCancelOrder(Long orderId);

    List<DelayOrderDetail> getDelayOrderList(Long workerId);
}
