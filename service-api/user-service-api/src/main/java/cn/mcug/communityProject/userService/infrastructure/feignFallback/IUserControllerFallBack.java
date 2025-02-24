package cn.mcug.communityProject.userService.infrastructure.feignFallback;

import cn.mcug.communityProject.userService.infrastructure.feignClient.IUserClient;
import cn.mcug.communityProject.userService.interfaces.dto.UserProfileEditDto;
import cn.mcug.communityProject.userService.interfaces.vo.UserBasicVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.stereotype.Component;

/**
 * UserController的降级响应
 * 使用方法：
 * - 继承IUserController实现feign客户端
 * - 在feign注解中添加@FeignClient(value = "user-service", fallback = IUserControllerFallBack.class)
 */
@Component
public class IUserControllerFallBack implements IUserClient {
    @Override
    public R<UserBasicVo> getUserInfoPublic(long userId) {
        return null;
    }

    @Override
    public R<UserBasicVo> getUserInfoSelf() {
        return null;
    }

    @Override
    public R<Object> updateUserInfo(UserProfileEditDto userProfileEditDto) {
        return null;
    }
}