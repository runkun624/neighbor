package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.temp.SaTempUtil;
import com.deeplove.neighborhelp.userService.interfaces.IController.IPhoneController;
import com.deeplove.neighborhelp.userService.domain.service.PhoneVerifyService;
import com.deeplove.neighborhelp.userService.interfaces.dto.PhoneVerifyDto;
import com.deeplove.community.common.core.response.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.R;

/**
 * 短信服务
 */
@RestController
public class PhoneController implements IPhoneController {

    @Autowired
    private PhoneVerifyService phoneVerifyService;

    /**
     * 获取手机验证码码
     *
     * @param phone 手机号
     * @return code
     */
    @Override
    public R<Object> getPhoneCode(String phone,String codeType) {
        if (phoneVerifyService.sendPhoneCode(phone,codeType)==false) {
            return R.fail(ApiResponse.PHONE_VERIFY_LIMITED.getCode(),ApiResponse.PHONE_VERIFY_LIMITED.getMsg());
        }
        return R.ok();
    }

    /**
     * 检查手机验证码和手机号
     * @param phoneVerifyDto 手机号和验证码
     * @return accessToken
     */
    @Override
    public R<String> checkPhoneCode(PhoneVerifyDto phoneVerifyDto) {
        if (!phoneVerifyService.checkPhoneCode(phoneVerifyDto.getPhone(), phoneVerifyDto.getAccessCodeOld())) {
            return R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        return R.ok();
    }
}
