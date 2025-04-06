package com.deeplove.neighborhelp.paymentService.dto.entity;

import lombok.Data;

import java.util.Date;

@Data
public class WechatPayCallbackResult {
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
    private Payer payer;
    private Amount amount;

    @Data
    public static class Payer {
        private String openid;
    }

    @Data
    public static class Amount {
        private Integer total;
        private Integer payerTotal;
        private String currency;
        private String payerCurrency;
    }
}
