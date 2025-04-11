package com.deeplove.neighborhelp.paymentService.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "wx.pay.v3")
public class WxPayConfig {
    private String appId;
    private String mchId;
    private String apiV3Key;
    private String privateKeyPath;
    private String notifyUrl;
    private String certSerialNo;
    private String domain;
}
