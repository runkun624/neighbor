package cn.mcug.communityProject.userService.controller;

import cn.dev33.satoken.temp.SaTempUtil;
import cn.mcug.communityProject.authentic.sdk.annotation.CheckApiAccess;
import cn.mcug.communityProject.userService.api.IController.IPhoneController;
import cn.mcug.communityProject.userService.pojo.Dto.PhoneVerifyDto;
import cn.mcug.communityProject.utils.ApiResponse;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PhoneController implements IPhoneController {

    @Override
    public ResponseEntity<R<String>> getPhoneCode(String phone) {

        String code = "123";
        return R.success(code).buildResponse();
    }

    @Override
    public ResponseEntity<R<String>> checkPhoneCode(PhoneVerifyDto phoneVerifyDto, String apiRequire) {

        // 校验成功
        return R.success(SaTempUtil.createToken(apiRequire, 30000)).buildResponse();
        //或        return R.buildResponse(ApiResponse.SUCCESS, SaTempUtil.createToken(apiRequire, 30000));
    }

    @Override
    @CheckApiAccess(apiAccess = "updatePhone")
    public ResponseEntity<R> updatePhone(PhoneVerifyDto phoneVerifyDto) {
        return null;
    }
}
