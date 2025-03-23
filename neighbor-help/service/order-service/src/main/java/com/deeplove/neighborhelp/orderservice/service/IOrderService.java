package com.deeplove.neighborhelp.orderservice.service;

import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;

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
}
