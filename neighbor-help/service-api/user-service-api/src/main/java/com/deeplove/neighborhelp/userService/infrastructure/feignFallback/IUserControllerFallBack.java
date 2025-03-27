package com.deeplove.neighborhelp.userService.infrastructure.feignFallback;

import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserPhoneEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserRealProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;

import com.ruoyi.common.core.domain.R;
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
    public R<UserProfileVo> getUserPublicProfile(long userId) {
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

    @Override
    public R<?> checkVerified() {
        return null;
    }
}