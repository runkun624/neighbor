package com.deeplove.neighborhelp.paymentService.service;

import com.deeplove.neighborhelp.paymentService.dto.WeChatAuthResponse;

import java.io.IOException;

public interface WeChatAuthService {
    WeChatAuthResponse getOpenid(String code) throws IOException;
}
