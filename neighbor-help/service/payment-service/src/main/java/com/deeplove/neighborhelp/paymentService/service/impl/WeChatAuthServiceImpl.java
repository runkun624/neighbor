package com.deeplove.neighborhelp.paymentService.service.impl;

import com.deeplove.neighborhelp.paymentService.config.WxPayConfig;
import com.deeplove.neighborhelp.paymentService.dto.WeChatAuthResponse;
import com.deeplove.neighborhelp.paymentService.service.WeChatAuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class WeChatAuthServiceImpl implements WeChatAuthService {

    private static final String AUTH_URL = "https://api.weixin.qq.com/sns/jscode2session";

    @Autowired
    private WxPayConfig wxPayConfig;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public WeChatAuthResponse getOpenid(String code) throws IOException {
        OkHttpClient client = new OkHttpClient();

        String url = String.format("%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                AUTH_URL,
                wxPayConfig.getAppId(),
                wxPayConfig.getSecretKey(),
                code);

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) {
            throw new IOException("Unexpected code " + response);
        }
        String responseBody = response.body().string();
        WeChatAuthResponse weChatAuthResponse = objectMapper.readValue(responseBody, WeChatAuthResponse.class);
//        if (weChatAuthResponse != null && weChatAuthResponse.getErrcode() == 40229) {
//            //无效的code
//
//        }
//        40163表示code已经被用了
        return weChatAuthResponse;
    }
}
