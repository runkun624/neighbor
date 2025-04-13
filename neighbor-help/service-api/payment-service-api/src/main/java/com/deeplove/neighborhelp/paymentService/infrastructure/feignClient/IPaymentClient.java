package com.deeplove.neighborhelp.paymentService.infrastructure.feignClient;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.paymentService.infrastructure.feignFallback.IPaymentControllerFallBack;
import com.deeplove.neighborhelp.paymentService.interfaces.IController.IPaymentController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        contextId = "paymentService", value = ServiceNameConstants.USER_SERVICE,
        fallback = IPaymentControllerFallBack.class
)
public interface IPaymentClient extends IPaymentController {
}
