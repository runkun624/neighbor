package com.deeplove.neighborhelp.paymentService.interfaces.dto.request;

import lombok.Data;

@Data
public class WeChatPayDTO {
    private long walletId;      //钱包id
    private String outTradeNo;   //订单号
    private long amount;       // 金额
    private String description;     // 商品描述
    private String wxCode;          // 用户的wx_code，用来获取openid
    private String attach;          // 附加数据
}
