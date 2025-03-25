package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.userService.interfaces.IController.IAccountController;
import com.deeplove.neighborhelp.userService.interfaces.dto.LoginDto;
import com.deeplove.neighborhelp.userService.application.UserApplication;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.community.common.core.response.R;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController implements IAccountController {

    @Autowired
    UserApplication userApplication;

    @Override
    public R<UserSysInfoVo> login(LoginDto loginDto) {
        Long userId = userApplication.login(
                loginDto.getPhone(),
                loginDto.getAccessCode()
        );
        UserSysInfoVo userSysInfoVo = userApplication.getUserSysInfo(userId);
        StpUtil.login(userId);
        userSysInfoVo.setLogin(true);
        userSysInfoVo.setAuthorization(StpUtil.getTokenValue());
        userSysInfoVo.setAuthorization(IdUtils.randomUUID());
        return R.fine(userSysInfoVo);
    }

    @Override
    public R<String> loginByWx(String code) {
        // todo: 请求微信拿到用户phone
        userApplication.loginByWxCode(code);
        return null;
    }

    @Override
    @SaCheckLogin
    public R<String> logout() {
        StpUtil.logout();
        return R.fine("good bye");
    }
}
