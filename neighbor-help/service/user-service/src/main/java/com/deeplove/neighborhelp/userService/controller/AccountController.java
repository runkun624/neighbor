package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.userService.interfaces.IController.IAccountController;
import com.deeplove.neighborhelp.userService.interfaces.dto.LoginByWXDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.LoginDto;
import com.deeplove.neighborhelp.userService.application.UserApplication;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账户管理
 */
@RestController
public class AccountController implements IAccountController {

    @Autowired
    UserApplication userApplication;

    /**
     * 手机号登录注册接口
     *
     * @param loginDto phone, verifyResult
     * @return accessToken
     **/
    @Override
    public R<UserSysInfoVo> login(LoginDto loginDto) {
        Long userId = userApplication.login(
                loginDto.getPhone(),
                loginDto.getAccessCode()
        );
        //手机号或者验证码为空 返回invalid_access
        if(userId==null){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        UserSysInfoVo userSysInfoVo = userApplication.getUserSysInfo(userId);
        StpUtil.login(userId);
        userSysInfoVo.setLogin(true);
        userSysInfoVo.setAuthorization(StpUtil.getTokenValue());
        return R.ok(userSysInfoVo);
    }

    /**
     * 微信登陆
     *
     * @return verifyResult
     */
    @Override
    public R<UserSysInfoVo> loginByWx(LoginByWXDto loginByWXDto) {
        Long userId=userApplication.loginByWxCode(loginByWXDto.getCode());
        if(userId==null){
            return R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        UserSysInfoVo userSysInfoVo = userApplication.getUserSysInfo(userId);
        StpUtil.login(userId);
        userSysInfoVo.setLogin(true);
        userSysInfoVo.setAuthorization(StpUtil.getTokenValue());
        return R.ok(userSysInfoVo);
    }

    /**
     * 退出登陆
     *
     * @return message
     */
    @Override
    @SaCheckLogin
    public R<Object> logout() {
        if(userApplication.logout()==false){
            return R.fail();
        }
        StpUtil.logout();
        return R.ok();
    }

}
