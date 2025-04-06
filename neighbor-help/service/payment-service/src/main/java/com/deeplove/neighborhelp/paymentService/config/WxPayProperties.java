package com.deeplove.neighborhelp.paymentService.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "wx.pay")
public class WxPayProperties {
    private String appId;          // 小程序appId
    private String mchId;         // 商户号
    private String mchKey="b0d3e082cd2a18c424dcc4a862bc32ce";        // 商户API密钥
    private String notifyUrl;     // 支付结果通知地址
    private String keyPath;       // 证书路径(退款时需要)
    private String tradeType = "JSAPI"; // 交易类型
    private String signType = "MD5";    // 签名类型
}
