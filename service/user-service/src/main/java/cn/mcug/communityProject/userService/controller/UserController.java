package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.mcug.communityProject.userService.api.IController.IUserController;
import cn.mcug.communityProject.userService.pojo.Vo.UserVo;
import cn.mcug.communityProject.userService.service.UserService;
import cn.mcug.communityProject.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController implements IUserController {
    @Autowired
    private UserService userService;

    @Override
    @SaCheckLogin
    public R<UserVo> getUserInfoPublic(Long id) {
        userService.getUserInfoPublic(id);
        return null;
    }

    @Override
    @SaCheckLogin
    public R<UserVo> getUserInfoSelf() {
        userService.getUserInfoSelf((long) StpUtil.getLoginId());
        return null;
    }

    @Override
    @SaCheckLogin
    public R<Object> updateUserInfo(UserVo userVo) {
        return null;
    }

}
