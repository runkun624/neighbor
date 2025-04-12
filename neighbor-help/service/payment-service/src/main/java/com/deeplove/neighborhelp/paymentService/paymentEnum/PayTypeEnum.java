package com.deeplove.neighborhelp.paymentService.paymentEnum;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum PayTypeEnum {
    WECHAT_PAY("WECHAT_PAY", "微信支付"),
    ALIPAY("ALIPAY", "支付宝"),
    BALANCE("BALANCE", "余额支付"),
    OTHER("OTHER", "其他支付");

    @EnumValue
    private final String code;
    private final String description;

    PayTypeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
