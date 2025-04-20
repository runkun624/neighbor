package com.deeplove.neighborhelp.userService.infrastructure.feignClient;

import com.deeplove.community.common.core.feign.FeignTokenInterceptor;
import com.deeplove.neighborhelp.userService.infrastructure.feignFallback.IUserControllerFallBack;
import com.deeplove.neighborhelp.userService.interfaces.IController.IUserController;
import com.deeplove.community.common.core.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(
        contextId = "userService",value = ServiceNameConstants.USER_SERVICE,
        fallback = IUserControllerFallBack.class,
        configuration = FeignTokenInterceptor.class
)
public interface IUserClient extends IUserController {
}
