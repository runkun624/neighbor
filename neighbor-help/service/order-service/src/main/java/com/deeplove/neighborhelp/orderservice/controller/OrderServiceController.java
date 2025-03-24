package com.deeplove.neighborhelp.orderservice.controller;

import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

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
}
