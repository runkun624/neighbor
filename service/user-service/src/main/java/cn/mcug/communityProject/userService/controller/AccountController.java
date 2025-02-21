package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.mcug.communityProject.authentic.sdk.annotation.CheckApiAccess;
import cn.mcug.communityProject.userService.api.IController.ILoginController;
import cn.mcug.communityProject.userService.pojo.Dto.LoginDto;
import cn.mcug.communityProject.userService.service.UserService;
import cn.mcug.communityProject.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController implements ILoginController {

    @Autowired
    UserService userService;

    @Override
    @CheckApiAccess(apiAccess = "login")
    public ResponseEntity<R<String>> login(LoginDto loginDto) {
        userService.login(loginDto.getPhone());
        return null;
    }

    @Override
    public ResponseEntity<R<String>> loginByWx(String code) {
        // todo: 请求微信拿到用户phone
        String phone = "12345678901";
        userService.login(phone);
        return null;
    }

    @Override
    @SaCheckLogin
    @CheckApiAccess(apiAccess = "logout")
    public ResponseEntity<R<String>> logout(String accessToken) {
        userService.logout((long) StpUtil.getLoginId());
        return null;
    }
}
