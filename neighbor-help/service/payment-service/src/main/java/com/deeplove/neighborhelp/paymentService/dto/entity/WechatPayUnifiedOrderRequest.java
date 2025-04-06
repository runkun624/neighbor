package com.deeplove.neighborhelp.paymentService.dto.entity;

import lombok.Data;

import java.util.Date;

@Data
public class WechatPayUnifiedOrderRequest {
    private String description;
    private String outTradeNo;
    private Date timeExpire;
    private String attach;
    private Integer total;
    private String openid;
}
