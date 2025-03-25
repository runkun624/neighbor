package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.temp.SaTempUtil;
import com.deeplove.neighborhelp.userService.application.VerifyApplication;
import com.deeplove.neighborhelp.userService.interfaces.IController.IVerifyController;
import com.deeplove.neighborhelp.userService.interfaces.dto.FacialVerifyDto;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.community.common.core.response.R;
import org.springframework.beans.factory.annotation.Autowired;

public class VerifyController implements IVerifyController {
    @Autowired
    private VerifyApplication verifyApplication;

    @Override
    public R<String> checkVerified(FacialVerifyDto facialVerifyDto) {
        if (!verifyApplication.checkVerified(facialVerifyDto)) {
            return R.bad(ApiResponse.INVALID_ACCESS);
        }
        return R.fine(SaTempUtil.createToken("verify", 60000));
    }
}
