package com.deeplove.neighborhelp.paymentService.dto.entity;

import lombok.Data;

import java.util.Date;

@Data
public class WechatPayOrderQueryResult {
    private String appid;
    private String mchid;
    private String outTradeNo;
    private String transactionId;
    private String tradeType;
    private String tradeState;
    private String tradeStateDesc;
    private String bankType;
    private String attach;
    private Date successTime;
    private WechatPayCallbackResult.Payer payer;
    private WechatPayCallbackResult.Amount amount;
}
