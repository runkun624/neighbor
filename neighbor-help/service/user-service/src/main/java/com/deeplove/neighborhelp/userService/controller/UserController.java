package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
import com.deeplove.neighborhelp.userService.domain.service.CheckVerifyService;
import com.deeplove.neighborhelp.userService.interfaces.IController.IUserController;
import com.deeplove.neighborhelp.userService.interfaces.dto.BaseDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserPhoneEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserProfileEditDto;
import com.deeplove.neighborhelp.userService.application.UserApplication;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserRealProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.community.common.core.response.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.R;
import java.util.function.Function;

@RestController
public class UserController implements IUserController {
    @Autowired
    private UserApplication userApplication;
    @Autowired
    private CheckVerifyService checkVerifyService;

    @Override
    public R<?> getUserPublicProfile(long userId) {
        UserProfileVo userProfileVo = userApplication.getUserPublicProfile(userId);
        if (userProfileVo == null) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        System.out.println(userProfileVo.toString());
        System.out.println(userId+"sex"+userProfileVo.getSex());
        return R.ok(userProfileVo);
    }

    @Override
    public R<?> getUserSelfProfile() {
        //用户未登录或者token过期都会报错
        if(!StpUtil.isLogin()){
            return R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        User user = userApplication.getUserEditableProfile((Long) StpUtil.getLoginId());
        if (user == null) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(user);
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
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<UserSysInfoVo> getSysInfo(Long userId) {
        return null;
    }

    @Override
    public R<?> checkVerified() {
        if(!StpUtil.isLogin()){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        Long userId=(Long) StpUtil.getLoginId();
        User user=checkVerifyService.CheckVerify(userId);
        if(user==null){
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        if(user.getRealName()==null||user.getIdNumber()==null){
            return R.ok("false");
        }
        return R.ok("true");
    }

    /**
     * 泛型的更新用户数据的操作，接受不同的dto和函数调用类型
     * @param updateFunc
     * @param dto
     * @return
     * @param <T>
     * @param <D>
     */
    private <T extends BaseDto, D> R<Object> handleUpdate(Function<T, D> updateFunc, T dto) {
        /*if (!StpUtil.isLogin()){
            return R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }*/
        if(dto.getUserId()==null){
            dto.setUserId((Long) StpUtil.getLoginId());
        }
        return updateFunc.apply(dto) != null ? R.ok() : R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
    }
}
