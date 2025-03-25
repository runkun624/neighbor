package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.interfaces.IController.IUserController;
import com.deeplove.neighborhelp.userService.interfaces.dto.BaseDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserPhoneEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserProfileEditDto;
import com.deeplove.neighborhelp.userService.application.UserApplication;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserRealProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.community.common.core.response.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.Function;

@RestController
public class UserController implements IUserController {
    @Autowired
    private UserApplication userApplication;

    @Override
    public R<UserProfileVo> getUserPublicProfile(long userId) {
        UserProfileVo userProfileVo = userApplication.getUserPublicProfile(userId);
        if (userProfileVo == null) {
            return R.bad(ApiResponse.USER_NOT_FOUND);
        }
        return R.fine(userProfileVo);
    }

    @Override
    public R<User> getUserSelfProfile() {
        User user = userApplication.getUserEditableProfile((Long) StpUtil.getLoginId());
        if (user == null) {
            return R.bad(ApiResponse.USER_NOT_FOUND);
        }
        return R.fine(user);
    }

    @Override
    public R<Object> updateUserInfo(UserProfileEditDto userProfileEditDto) {
        return handleUpdate(userApplication::updateUserCompleteProfile, userProfileEditDto);
    }

    @Override
    public R<Object> updatePhone(UserPhoneEditDto userPhoneEditDto) {
        return handleUpdate(userApplication::updateUserProfile, userPhoneEditDto);
    }

    @Override
    public R<Object> updateVerify(UserRealProfileEditDto userRealProfileEditDto) {
        return handleUpdate(userApplication::updateUserProfile, userRealProfileEditDto);
    }

    @Override
    public R<Object> deleteUser() {
        if(!userApplication.deleteUser((Long) StpUtil.getLoginId())){
            return R.bad(ApiResponse.USER_NOT_FOUND);
        }
        return R.fine();
    }

    @Override
    public R<UserSysInfoVo> getSysInfo(Long userId) {
        return null;
    }

    private <T extends BaseDto, D> R<Object> handleUpdate(Function<T, D> updateFunc, T dto) {
        if (dto.getUserId() == null) dto.setUserId((Long) StpUtil.getLoginId());
        return updateFunc.apply(dto) != null ? R.fine() : R.bad(ApiResponse.USER_NOT_FOUND);
    }
}
