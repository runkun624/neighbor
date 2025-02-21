package cn.mcug.communityProject.userService.api.feign;

import cn.mcug.communityProject.userService.api.IController.ILoginController;
import cn.mcug.communityProject.userService.api.IController.IPhoneController;
import cn.mcug.communityProject.userService.api.IController.IUserController;
import cn.mcug.communityProject.userService.api.IController.IVerifyController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "user-service",
        fallback = IUserControllerFallBack.class
)
public interface IUserClient extends IUserController, IPhoneController, ILoginController, IVerifyController {
}
