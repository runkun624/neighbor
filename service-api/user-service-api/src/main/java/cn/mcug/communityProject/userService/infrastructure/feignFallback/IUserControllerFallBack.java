package cn.mcug.communityProject.userService.infrastructure.feignFallback;

import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.userService.infrastructure.feignClient.IUserClient;
import cn.mcug.communityProject.userService.interfaces.dto.UserPhoneEditDto;
import cn.mcug.communityProject.userService.interfaces.dto.UserProfileEditDto;
import cn.mcug.communityProject.userService.interfaces.dto.UserRealProfileEditDto;
import cn.mcug.communityProject.userService.interfaces.vo.UserSysInfoVo;
import cn.mcug.communityProject.common.core.response.R;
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
    public R<User> getUserPublicProfile(long userId) {
        return null;
    }

    @Override
    public R<User> getUserSelfProfile() {
        return null;
    }

    @Override
    public R<Object> updateUserInfo(UserProfileEditDto userProfileEditDto) {
        return null;
    }

    @Override
    public R<Object> updatePhone(UserPhoneEditDto userPhoneEditDto) {
        return null;
    }

    @Override
    public R<Object> updateVerify(UserRealProfileEditDto userRealProfileEditDto) {
        return null;
    }

    @Override
    public R<Object> deleteUser() {
        return null;
    }

    @Override
    public R<UserSysInfoVo> getSysInfo(Long userId) {
        return null;
    }
}