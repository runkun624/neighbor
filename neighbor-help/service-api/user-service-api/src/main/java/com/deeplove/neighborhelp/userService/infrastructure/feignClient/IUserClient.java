package com.deeplove.neighborhelp.userService.infrastructure.feignClient;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.userService.infrastructure.feignFallback.IUserControllerFallBack;
import com.deeplove.neighborhelp.userService.interfaces.IController.IUserController;
import com.ruoyi.common.security.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        contextId = "userService",value = ServiceNameConstants.USER_SERVICE,
        fallback = IUserControllerFallBack.class,configuration = FeignRequestInterceptor.class
)
public interface IUserClient extends IUserController {
}
