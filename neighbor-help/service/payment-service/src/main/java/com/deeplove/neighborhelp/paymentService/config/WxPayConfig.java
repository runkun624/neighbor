package com.deeplove.neighborhelp.paymentService.config;

import com.wechat.pay.contrib.apache.httpclient.util.PemUtil;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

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
    private String secretKey;

    // 必须提供setter方法
    public void setPrivateKeyPath(String privateKeyPath) {
        this.privateKeyPath = privateKeyPath;
    }

    @Bean
    public Config weChatPayConfig() throws IOException {

        // 路径处理（兼容classpath:和直接路径）
        String path = privateKeyPath.startsWith("classpath:")
                ? privateKeyPath.substring(10)
                : privateKeyPath;

        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            throw new IllegalStateException("微信支付私钥文件未找到: " + path);
        }

        String pemContent = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        return new RSAAutoCertificateConfig.Builder()
                .merchantId(mchId)
                .privateKey(PemUtil.loadPrivateKey(pemContent))
                .merchantSerialNumber(certSerialNo)
                .apiV3Key(apiV3Key)
                .build();
    }

    @Bean
    public String weChatPayAppId() {
        return appId;
    }

    @Bean
    public String weChatPayNotifyUrl() {
        return notifyUrl;
    }

    public String getMchId() {
        return mchId;
    }
}
