package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.mcug.communityProject.authentic.sdk.annotation.CheckApiAccess;
import cn.mcug.communityProject.userService.interfaces.IController.IAccountController;
import cn.mcug.communityProject.userService.interfaces.dto.LoginDto;
import cn.mcug.communityProject.userService.application.UserApplication;
import cn.mcug.communityProject.utils.response.ApiResponse;
import cn.mcug.communityProject.utils.response.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController implements IAccountController {

    @Autowired
    UserApplication userApplication;

    @Override
    @CheckApiAccess(apiAccess = "login")
    public R<String> login(LoginDto loginDto) {
        Long userId = userApplication.login(loginDto.getPhone());
        if (userId == null) {
            return R.bad(ApiResponse.PHONE_INVALID);
        }
        StpUtil.login(userId);
        return R.fine(StpUtil.getTokenValue());
    }

    @Override
    public R<String> loginByWx(String code) {
        // todo: 请求微信拿到用户phone
        String phone = userApplication.getWxUserPhone(code);
        userApplication.login(phone);
        return null;
    }

    @Override
    @SaCheckLogin
    public R<String> logout() {
        StpUtil.logout();
        return R.fine("good bye");
    }
}
