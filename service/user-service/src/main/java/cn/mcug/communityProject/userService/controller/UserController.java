package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.mcug.communityProject.userService.api.IController.IUserController;
import cn.mcug.communityProject.userService.pojo.dto.UserProfileEditDto;
import cn.mcug.communityProject.userService.pojo.vo.UserBasicVo;
import cn.mcug.communityProject.userService.service.UserService;
import cn.mcug.communityProject.utils.ApiResponse;
import cn.mcug.communityProject.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController implements IUserController {
    @Autowired
    private UserService userService;

    @Override
    public R<UserBasicVo> getUserInfoPublic(long userId) {
        UserBasicVo userBasicVo = userService.getUserInfoPublic(userId);
        if (userBasicVo == null) {
            return R.bad(ApiResponse.USER_NOT_EXIST);
        }
        return R.fine(userBasicVo);
    }

    @Override
    public R<UserBasicVo> getUserInfoSelf() {
        UserBasicVo userBasicVo = userService.getUserInfoSelf((long) StpUtil.getLoginId());
        if (userBasicVo == null) {
            return R.bad(ApiResponse.USER_NOT_EXIST);
        }
        return R.fine(userBasicVo);
    }

    @Override
    public R<Object> updateUserInfo(UserProfileEditDto userProfileEditDto) {
        if (userProfileEditDto.getUserId() == null) {
            userProfileEditDto.setUserId((long) StpUtil.getLoginId());
        }
        if (userService.updateUserProfile(userProfileEditDto)) {

        }
        return null;
    }

}
