package com.deeplove.neighborhelp.paymentService.dto.entity;

import lombok.Data;

@Data
public class WechatPayRefundRequest {
    private String outTradeNo;
    private String outRefundNo;
    private String reason;
    private Integer refund;
    private Integer total;
}
