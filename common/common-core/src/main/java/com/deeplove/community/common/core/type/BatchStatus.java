package com.deeplove.community.common.core.type;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum BatchStatus {
    PENDING("pending"),
    SUCCESS("success"),
    FAILURE("failure"),
    ;
    @EnumValue
    private final String value;

    BatchStatus(String value) {
        this.value = value;
    }

}
