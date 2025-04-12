package com.deeplove.neighborhelp.paymentService.paymentEnum;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum AddMoneyStatusEnum {
    PENDING("pending", "待处理"),
    PROCESSING("processing", "处理中"),
    COMPLETED("completed", "已完成"),
    FAILED("failed", "失败");

    @EnumValue
    private final String code;
    private final String description;

    AddMoneyStatusEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
