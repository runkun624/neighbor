package com.deeplove.neighborhelp.paymentService.dto;

import lombok.Data;

@Data
public class WeChatPayNotifyDTO {
    private String appid;           // 应用ID
    private String mchid;          // 商户号
    private String outTradeNo;     // 商户订单号
    private String transactionId;  // 微信支付订单号
    private String tradeType;      // 交易类型
    private String tradeState;     // 交易状态
    private String successTime;    // 支付完成时间
    private Integer total;         // 订单金额(分)
    private String attach;         // 附加数据
}