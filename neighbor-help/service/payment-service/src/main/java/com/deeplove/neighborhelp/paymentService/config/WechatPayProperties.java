package com.deeplove.neighborhelp.paymentService.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "wechat.pay.v3")
public class WechatPayProperties {
    private String appId;
    private String mchId;
    private String mchKey;
    private String apiV3Key;
    private String certPath;
    private String notifyUrl;
    private String domain;
}
