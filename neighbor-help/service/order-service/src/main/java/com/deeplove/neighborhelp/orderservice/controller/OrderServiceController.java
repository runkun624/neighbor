package com.deeplove.neighborhelp.orderservice.controller;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.order.service.api.model.OrderStatusStats;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

/**
 * order service对外接口
 **/
@Controller
public class OrderServiceController {
    @Autowired
    IOrderService orderService;
    /**
     * 根据用户id获取定向订单
     *
     * @param workerId
     * @return
     */
    @GetMapping("/order/direct")
    R<List<CommunityOrder>> getDirectOrderList(long workerId) {
        if (workerId <= 0) {
            return R.fail("worker id invalid");
        }
        return R.ok(orderService.getDirectOrderListByWorkerId(workerId));
    }

    /**
     * 根据用户id获取附近订单，按照距离排序
     *
     * @param workerId
     * @param centGeoHash geohash
     * @param level       范围
     * @return
     */
    @GetMapping("/order/matchgeo")
    R<List<CommunityOrder>> getNearbyOrderList(long workerId, String centGeoHash, int level) {
        return R.ok(orderService.getNearbyOrderList(centGeoHash, level));
    }

    /**
     * 获取订单所有状态的统计
     *
     * @return
     */
    @GetMapping("/orders/statistics/status")
    R<OrderStatusStats> getStatisticsOrderList(){
        return R.ok(orderService.getOrderStatusStats());
    }

    /**
     * 修改订单
     *
     * @param userId
     * @param order
     * @return
     */
    @PutMapping("/order/user/{orderIdId}")
    R<Void> updateOrderDetail(@PathVariable("orderIdId") Long userId, @RequestBody CommunityOrder order) {
        if(orderService.updateOrderDetail(userId, order)) {
            return R.ok();
        }
        return R.fail(ApiResponse.ORDER_ACCEPTED.getCode(),ApiResponse.ORDER_ACCEPTED.getMsg());
    }

    /**
     * 发送广播订单
     *
     * @param order
     * @return
     */
    @PostMapping("/order/user")
    R<Void> sendBroadcastOrder(@RequestBody CommunityOrder order){
        if(orderService.createBroadcastOrder(order)){
            return R.ok();
        }
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }
}
