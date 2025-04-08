package com.deeplove.neighborhelp.paymentService.dto.entity;

import lombok.Data;

import java.util.Date;

@Data
public class WechatPayRefundResult {
    private String refundId;
    private String outRefundNo;
    private String transactionId;
    private String outTradeNo;
    private String channel;
    private String userReceivedAccount;
    private Date successTime;
    private String status;
    private Amount amount;

    @Data
    public static class Amount {
        private Integer refund;
        private Integer total;
        private String currency;
    }
}
