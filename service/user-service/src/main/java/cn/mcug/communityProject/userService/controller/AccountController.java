package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.userService.interfaces.IController.IAccountController;
import cn.mcug.communityProject.userService.interfaces.dto.LoginDto;
import cn.mcug.communityProject.userService.application.UserApplication;
import cn.mcug.communityProject.userService.interfaces.vo.UserSysInfoVo;
import cn.mcug.communityProject.utils.response.ApiResponse;
import cn.mcug.communityProject.utils.response.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController implements IAccountController {

    @Autowired
    UserApplication userApplication;

    @Override
    public R<UserSysInfoVo> login(LoginDto loginDto) {
        StpUtil.getRoleList();
        Long userId = userApplication.login(
                loginDto.getPhone(),
                loginDto.getAccessCode()
        );
        if (userId == null) {
            return R.bad(ApiResponse.PHONE_INVALID);
        }
        UserSysInfoVo userSysInfoVo = userApplication.getUserSysInfo(userId);
        StpUtil.login(userId);
        userSysInfoVo.setLogin(true);
        userSysInfoVo.setAuthorization(StpUtil.getTokenValue());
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
