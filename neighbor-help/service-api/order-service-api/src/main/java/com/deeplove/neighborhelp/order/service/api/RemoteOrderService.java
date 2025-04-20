package com.deeplove.neighborhelp.order.service.api;

import com.deeplove.neighborhelp.order.service.api.factory.RemoteOrderFallbackFactory;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.order.service.api.model.OrderStatusStats;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderTag;
import com.ruoyi.common.security.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import com.deeplove.community.common.core.constant.ServiceNameConstants;

import java.util.List;

import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 订单模块提供的远程调用接口
 */
@FeignClient(contextId = "remoteOrderService", value = ServiceNameConstants.ORDER_SERVICE, fallbackFactory = RemoteOrderFallbackFactory.class, configuration = FeignRequestInterceptor.class)
public interface RemoteOrderService {

    /**
     * 根据用户id获取定向订单
     *
     * @param workerId
     * @return
     */
    @GetMapping("/order/direct")
    R<List<OrderDetail>> getDirectOrderList(@RequestParam long workerId);

    /**
     * 根据用户id获取附近订单，按照距离排序
     *
     * @param workerId
     * @param centGeoHash geohash
     * @param level 范围
     * @return
     */
    @GetMapping("/order/matchgeo")
    R<List<OrderDetail>> getNearbyOrderList(@RequestParam long workerId, @RequestParam String centGeoHash, @RequestParam int level);

    /**
     * 获取订单所有状态的统计
     *
     * @return
     */
    @GetMapping("/orders/statistics/status")
    R<OrderStatusStats> getStatisticsOrderList();

    /**
     * 更新订单信息
     *
     * @param userId
     * @param order
     * @return
     */
    @PutMapping("/order/user/{orderId}")
    R<Void> updateOrderDetail(@PathVariable("orderId") Long userId, @RequestBody CommunityOrder order);

    /**
     * 发送广播订单
     *
     * @param order
     * @return
     */
    @PostMapping("/order/user")
    R<Void> sendBroadcastOrder(@RequestBody CommunityOrder order);

    /**
     * 此接口需要实现缓存查询
     *
     * @param orderIdList
     * @return
     */
    @PostMapping("/order/getbylist")
    R<List<OrderDetail>> getOrderListByIdList(@RequestBody List<Long> orderIdList);

    /**
     * 获取订单的技能标签
     *
     * @param id 订单编号
     * @return 订单技能
     */
    @GetMapping("/orders/tags/{id}")
    R<List<OrderTag>> getOrderTagListByOrder(@PathVariable("id") Long id);
}
