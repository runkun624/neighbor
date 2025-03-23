package com.deeplove.neighborhelp.orderservice.controller;

import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.ruoyi.common.core.domain.R;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * order service对外接口
 **/
@Controller
public class OrderServiceController {
    /**
     * 根据用户id获取定向订单
     *
     * @param workerId
     * @return
     */
    @GetMapping("/order/direct")
    R<List<CommunityOrder>> getDirectOrderList(long workerId) {
        return null;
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
        return null;
    }
}
