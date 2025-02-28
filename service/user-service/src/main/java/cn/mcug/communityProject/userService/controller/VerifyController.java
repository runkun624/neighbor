package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.temp.SaTempUtil;
import cn.mcug.communityProject.userService.application.VerifyApplication;
import cn.mcug.communityProject.userService.interfaces.IController.IVerifyController;
import cn.mcug.communityProject.userService.interfaces.dto.FacialVerifyDto;
import cn.mcug.communityProject.userService.interfaces.vo.VerifyVo;
import cn.mcug.communityProject.utils.ApiResponse;
import cn.mcug.communityProject.utils.R;
import org.springframework.beans.factory.annotation.Autowired;

public class VerifyController implements IVerifyController {
    @Autowired
    private VerifyApplication verifyApplication;

    @Override
    public R<String> checkVerified(FacialVerifyDto facialVerifyDto) {
        if (!verifyApplication.checkVerified(facialVerifyDto)) {
            return R.bad(ApiResponse.VERIFY_FAILED);
        }
        return R.fine(SaTempUtil.createToken("verify", 60000));
    }
}
