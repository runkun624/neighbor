package com.deeplove.neighborhelp.paymentService.interfaces.dto.response;

import lombok.Data;

@Data
public class JsapiResponse {

    private String appId; // 小程序ID
    private String timestamp;// 时间戳
    private String nonceStr;// 随机字符串
    private String packageVal;//prepay_id=xxx
    private String signType;// 签名类型  RSA
    private String paySign;// 签名

}
