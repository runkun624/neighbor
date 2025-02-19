package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.mcug.communityProject.userService.api.IController.IUserController;
import cn.mcug.communityProject.userService.api.feign.IUserClient;
import cn.mcug.communityProject.userService.pojo.Vo.UserVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController implements IUserController {
    @Override
    @SaCheckLogin
    public ResponseEntity<R<UserVo>> getUserInfoInvisible(Long id) {
        return null;
    }

    @Override
    @SaCheckLogin
    public ResponseEntity<R<UserVo>> getUserSelfInfo() {
        return null;
    }

    @Override
    @SaCheckLogin
    public ResponseEntity<R> updateUserInfo(UserVo userVo) {
        return null;
    }
}
