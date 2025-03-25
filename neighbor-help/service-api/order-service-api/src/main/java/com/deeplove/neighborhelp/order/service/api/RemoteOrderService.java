package com.deeplove.neighborhelp.order.service.api;

import com.deeplove.neighborhelp.order.service.api.factory.RemoteOrderFallbackFactory;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import org.springframework.cloud.openfeign.FeignClient;
import com.deeplove.community.common.core.constant.ServiceNameConstants;

import java.util.List;

import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 订单模块提供的远程调用接口
 */
@FeignClient(contextId = "remoteOrderService", value = ServiceNameConstants.ORDER_SERVICE, fallbackFactory = RemoteOrderFallbackFactory.class)
public interface RemoteOrderService {

    /**
     * 根据用户id获取定向订单
     *
     * @param workerId
     * @return
     */
    @GetMapping("/order/direct")
    R<List<CommunityOrder>> getDirectOrderList(long workerId);

    /**
     * 根据用户id获取附近订单，按照距离排序
     *
     * @param workerId
     * @param centGeoHash geohash
     * @param level 范围
     * @return
     */
    @GetMapping("/order/matchgeo")
    R<List<CommunityOrder>> getNearbyOrderList(long workerId, String centGeoHash, int level);
}
