package com.deeplove.neighborhelp.pricing.serivce.api;


import com.deeplove.community.common.core.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(contextId = "remoteOrderService", value = ServiceNameConstants.PRICING_SERVICE)
public interface RemotePricingService {


}
