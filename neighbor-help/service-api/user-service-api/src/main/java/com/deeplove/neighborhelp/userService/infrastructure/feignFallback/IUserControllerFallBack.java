package com.deeplove.neighborhelp.userService.infrastructure.feignFallback;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserPhoneEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserRealProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.VerifyVolunteerDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;

import com.ruoyi.common.core.domain.R;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * UserController的降级响应
 * 使用方法：
 * - 继承IUserController实现feign客户端
 * - 在feign注解中添加@FeignClient(value = "user-service", fallback = IUserControllerFallBack.class)
 */
@Component
public class IUserControllerFallBack implements IUserClient {
    @Override
    public R getUserPublicProfile(long userId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R getUserSelfProfile() {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R updateUserInfo(UserProfileEditDto userProfileEditDto) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R updatePhone(UserPhoneEditDto userPhoneEditDto) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R updateVerify(UserRealProfileEditDto userRealProfileEditDto) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R verifyVolunteer(VerifyVolunteerDto verifyVolunteerDto) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R updateAvatar(MultipartFile file) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public List<UserSysInfoVo> getUserListByIds(List<Long> UserIds) {
        return null;
    }


    @Override
    public R deleteUser(String verifyResult) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R getSysInfo(Long userId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R checkVerified() {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }
}