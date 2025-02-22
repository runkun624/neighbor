package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.temp.SaTempUtil;
import cn.mcug.communityProject.authentic.sdk.annotation.CheckApiAccess;
import cn.mcug.communityProject.userService.api.IController.IPhoneController;
import cn.mcug.communityProject.userService.pojo.Dto.PhoneVerifyDto;
import cn.mcug.communityProject.userService.service.PhoneService;
import cn.mcug.communityProject.userService.service.UserService;
import cn.mcug.communityProject.utils.R;
import cn.mcug.communityProject.utils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PhoneController implements IPhoneController {

    @Autowired
    private PhoneService phoneService;
    @Autowired
    private UserService userService;

    @Override
    public R<String> getPhoneCode(String phone) {
        String code = phoneService.sendPhoneCode(phone);
        if (code == null) {
            return R.bad(ApiResponse.PHONE_CODE_NOT_EXPIRED);
        }
        return R.fine(code);
    }

    @Override
    public R<String> checkPhoneCode(PhoneVerifyDto phoneVerifyDto, String apiRequire) {
        if (!phoneService.checkPhoneCode(phoneVerifyDto.getPhone(), phoneVerifyDto.getAccessToken())) {
            return R.bad(ApiResponse.PHONE_CODE_WRONG);
        }
        return R.fine(SaTempUtil.createToken(apiRequire, 60000));
    }

    @Override
    @CheckApiAccess(apiAccess = "updatePhone")
    public R<Object> updatePhone(PhoneVerifyDto phoneVerifyDto) {
        userService.updatePhone(phoneVerifyDto.getPhone());
        return R.fine();
    }
}
