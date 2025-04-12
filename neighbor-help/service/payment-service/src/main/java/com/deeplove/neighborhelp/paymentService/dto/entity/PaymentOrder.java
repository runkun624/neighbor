package com.deeplove.neighborhelp.paymentService.dto.entity;

import lombok.Data;

import java.util.Date;

@Data
public class PaymentOrder {
    private Long id;
    private String orderNo;          // 商户订单号
    private String transactionId;   // 微信支付订单号
    private long amount;      // 订单金额
    private Integer status;         // 支付状态 0-未支付 1-支付成功 2-支付失败
    private String payType;         // 支付类型 JSAPI/NATIVE/APP/H5
    private String openid;          // 用户openid(JSAPI支付需要)
    private Date createTime;
    private Date updateTime;
    private String attach;          // 附加数据
    private String notifyResult;    // 回调结果
}