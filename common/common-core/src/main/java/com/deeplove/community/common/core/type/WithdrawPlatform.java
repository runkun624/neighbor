package com.deeplove.community.common.core.type;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum WithdrawPlatform {
    WX_PAY("wxPay"),
    ;

    @EnumValue
    private final String platformKey;

    WithdrawPlatform(String platformKey) {
        this.platformKey = platformKey;
    }

}
