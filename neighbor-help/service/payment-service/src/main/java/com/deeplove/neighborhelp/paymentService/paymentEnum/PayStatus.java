package com.deeplove.neighborhelp.paymentService.paymentEnum;

public enum PayStatus {
    /**
     * 未支付，刚创建
     */
    NOTPAY,
    /**
     * 支付成功
     */
    SUCCESS,
    /**
     * 转入退款
     */
    REFUND,
    /**
     * 交易关闭
     */
    CLOSED
}
