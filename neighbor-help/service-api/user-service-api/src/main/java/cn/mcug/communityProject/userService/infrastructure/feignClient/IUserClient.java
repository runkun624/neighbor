package cn.mcug.communityProject.userService.infrastructure.feignClient;

import cn.mcug.communityProject.userService.infrastructure.feignFallback.IUserControllerFallBack;
import cn.mcug.communityProject.userService.interfaces.IController.IUserController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "user-service",
        fallback = IUserControllerFallBack.class
)
public interface IUserClient extends IUserController {
}
