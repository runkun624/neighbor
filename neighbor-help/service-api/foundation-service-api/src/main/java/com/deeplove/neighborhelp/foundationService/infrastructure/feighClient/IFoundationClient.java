package com.deeplove.neighborhelp.foundationService.infrastructure.feighClient;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.community.common.core.feign.FeignConfig;
import com.deeplove.neighborhelp.foundationService.interfaces.IController.IFoundationController;
import org.springframework.cloud.openfeign.FeignClient;
import com.deeplove.neighborhelp.foundationService.infrastructure.feighFallback.IFoundationControllerFallBack;
@FeignClient(
        contextId = "foundationService",value = ServiceNameConstants.FOUNDATION_SERVICE,
        fallback = IFoundationControllerFallBack.class,
        configuration = FeignConfig.class
)
public interface IFoundationClient extends IFoundationController {
}
