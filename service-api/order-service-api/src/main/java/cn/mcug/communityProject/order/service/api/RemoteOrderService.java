package cn.mcug.communityProject.order.service.api;

import cn.mcug.communityProject.order.service.api.factory.RemoteOrderFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import cn.mcug.communityProject.common.core.constant.ServiceNameConstants;

/**
 * 订单模块提供的远程调用接口
 */
@FeignClient(contextId = "remoteOrderService", value = ServiceNameConstants.ORDER_SERVICE, fallbackFactory = RemoteOrderFallbackFactory.class)
public interface RemoteOrderService {
}
