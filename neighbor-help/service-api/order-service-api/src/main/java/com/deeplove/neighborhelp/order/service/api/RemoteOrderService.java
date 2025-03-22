package com.deeplove.neighborhelp.order.service.api;

import com.deeplove.neighborhelp.order.service.api.factory.RemoteOrderFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import com.deeplove.community.common.core.constant.ServiceNameConstants;

/**
 * 订单模块提供的远程调用接口
 */
@FeignClient(contextId = "remoteOrderService", value = ServiceNameConstants.ORDER_SERVICE, fallbackFactory = RemoteOrderFallbackFactory.class)
public interface RemoteOrderService {
}
