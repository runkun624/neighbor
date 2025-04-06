package com.deeplove.neighborhelp.paymentService.config;

import com.github.wxpay.sdk.WXPay;
import com.github.wxpay.sdk.WXPayConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;

@Configuration
public class WxPayConfig {
    @Autowired
    private WxPayProperties wxPayProperties;

    @Bean
    public WXPay wxPay() throws Exception {
        return new WXPay(new WXPayConfig() {
            @Override
            public String getAppID() {
                return wxPayProperties.getAppId();
            }

            @Override
            public String getMchID() {
                return wxPayProperties.getMchId();
            }

            @Override
            public String getKey() {
                return wxPayProperties.getMchKey();
            }

            @Override
            public InputStream getCertStream() {
                // 退款时需要证书，这里返回证书的InputStream
                return null;
            }

            @Override
            public int getHttpConnectTimeoutMs() {
                return 8000;
            }

            @Override
            public int getHttpReadTimeoutMs() {
                return 10000;
            }
        });
    }
}
