package com.deeplove.neighborhelp.paymentService.interfaces.dto;

import lombok.Data;

@Data
public class WxPayUnifiedOrderDto {
    private String openid;       // 用户openid
    private String body;         // 商品描述
    private String outTradeNo;   // 商户订单号
    private int totalFee;        // 订单总金额(单位分)
    private String spbillCreateIp; // 终端IP
    private String attach;       // 附加数据
    private String timeStart;    // 交易起始时间
    private String timeExpire;   // 交易结束时间
}