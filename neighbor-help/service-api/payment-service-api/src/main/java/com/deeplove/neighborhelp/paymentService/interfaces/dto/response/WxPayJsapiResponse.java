package com.deeplove.neighborhelp.paymentService.interfaces.dto.response;

import lombok.Data;

@Data
public class WxPayJsapiResponse {
    private String appId;     // 小程序ID
    private String timeStamp; // 时间戳
    private String nonceStr;  // 随机字符串
    private String packageValue; // prepay_id=xxx
    private String signType;  // 签名类型
    private String paySign;   // 签名

    // 前端需要的字段别名
    public String getPackage() {
        return packageValue;
    }
}
