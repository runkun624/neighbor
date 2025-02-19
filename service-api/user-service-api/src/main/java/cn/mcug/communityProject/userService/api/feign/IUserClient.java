package cn.mcug.communityProject.userService.api.feign;

import cn.mcug.communityProject.userService.api.IController.IUserController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "user-service",
        fallback = IUserControllerFallBack.class
)
public interface IUserClient extends IUserController {
}
