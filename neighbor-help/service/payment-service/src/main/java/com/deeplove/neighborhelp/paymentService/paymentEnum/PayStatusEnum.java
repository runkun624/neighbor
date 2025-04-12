package com.deeplove.neighborhelp.paymentService.paymentEnum;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum PayStatusEnum {
    SUCCESS("SUCCESS", "支付成功"),
    REFUND("REFUND", "已退款"),
    NOTPAY("NOTPAY", "未支付"),
    CLOSED("CLOSED", "已关闭");

    @EnumValue
    private final String code;
    private final String description;

    PayStatusEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
