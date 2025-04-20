package com.deeplove.neighborhelp.paymentService.interfaces.paymentEnum;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum PayStatusEnum {
    SUCCESS("SUCCESS", "支付成功"),
    REFUND("REFUND", "已退款"),
    NOTPAY("NOTPAY", "未支付"),
    CLOSED("CLOSED", "已关闭"),
    REVOKED("REVOKED",""),
    USERPAYING("USERPAYING",""),
    PAYERROR("PAYERROR",""),
    ACCEPT("ACCEPT","");

    @EnumValue
    private final String code;
    private final String description;

    PayStatusEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }
    private static final Map<String, PayStatusEnum> map = new HashMap<>();
    static {
        for (PayStatusEnum payStatusEnum : PayStatusEnum.values()) {
            map.put(payStatusEnum.getCode(), payStatusEnum);
        }
    }

    public static PayStatusEnum getstatus(com.wechat.pay.java.service.payments.model.Transaction.TradeStateEnum tradeStateEnum) {
        return map.get(tradeStateEnum.toString());
    }
}
