package com.deeplove.neighborhelp.userService.infrastructure.feignClient;

import com.deeplove.neighborhelp.userService.infrastructure.feignFallback.IUserControllerFallBack;
import com.deeplove.neighborhelp.userService.interfaces.IController.IUserController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "user-service",
        fallback = IUserControllerFallBack.class
)
public interface IUserClient extends IUserController {
}
