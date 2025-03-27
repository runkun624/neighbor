package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.temp.SaTempUtil;
import com.deeplove.neighborhelp.userService.interfaces.IController.IPhoneController;
import com.deeplove.neighborhelp.userService.domain.service.PhoneVerifyService;
import com.deeplove.neighborhelp.userService.interfaces.dto.PhoneVerifyDto;
import com.deeplove.community.common.core.response.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.R;
@RestController
public class PhoneController implements IPhoneController {

    @Autowired
    private PhoneVerifyService phoneVerifyService;

    @Override
    public R<String> getPhoneCode(String phone) {
        String code = phoneVerifyService.sendPhoneCode(phone);
        if (code == null) {
            return R.fail(ApiResponse.PHONE_VERIFY_LIMITED.getCode(),ApiResponse.PHONE_VERIFY_LIMITED.getMsg());
        }
        return R.ok(code);
    }

    @Override
    public R<String> checkPhoneCode(PhoneVerifyDto phoneVerifyDto, String apiRequire) {
        if (!phoneVerifyService.checkPhoneCode(phoneVerifyDto.getPhone(), phoneVerifyDto.getAccessToken())) {
            return R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        return R.ok(SaTempUtil.createToken(apiRequire, 60000));
    }
}
