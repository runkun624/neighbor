package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.temp.SaTempUtil;
import cn.mcug.communityProject.authentic.sdk.annotation.CheckApiAccess;
import cn.mcug.communityProject.userService.interfaces.IController.IPhoneController;
import cn.mcug.communityProject.userService.application.PhoneVerifyApplication;
import cn.mcug.communityProject.userService.interfaces.dto.PhoneVerifyDto;
import cn.mcug.communityProject.utils.R;
import cn.mcug.communityProject.utils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PhoneController implements IPhoneController {

    @Autowired
    private PhoneVerifyApplication phoneVerifyApplication;

    @Override
    public R<String> getPhoneCode(String phone) {
        String code = phoneVerifyApplication.sendPhoneCode(phone);
        if (code == null) {
            return R.bad(ApiResponse.PHONE_CODE_NOT_EXPIRED);
        }
        return R.fine(code);
    }

    @Override
    public R<String> checkPhoneCode(PhoneVerifyDto phoneVerifyDto, String apiRequire) {
        if (!phoneVerifyApplication.checkPhoneCode(phoneVerifyDto.getPhone(), phoneVerifyDto.getAccessToken())) {
            return R.bad(ApiResponse.PHONE_CODE_WRONG);
        }
        return R.fine(SaTempUtil.createToken(apiRequire, 60000));
    }
}
