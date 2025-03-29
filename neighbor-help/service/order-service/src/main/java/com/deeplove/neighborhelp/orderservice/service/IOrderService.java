package com.deeplove.neighborhelp.orderservice.service;

import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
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
    List<CommunityOrder> getDirectOrderListByWorkerId(long workerId);

    /**
     * 获取附近订单，根据距离排序，不需要分页
     *
     * @param centGeoHash geohash
     * @param level 级别，0~3
     * @return 附近的订单
     */
    List<CommunityOrder> getNearbyOrderList(String centGeoHash, int level);

    /**
     * 获取订单统计信息
     *
     * @return
     */
    OrderStatusStats getOrderStatusStats();

    Boolean updateOrderDetail(Long orderId, CommunityOrder order);

    Boolean createBroadcastOrder(CommunityOrder order);
}
