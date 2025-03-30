package com.deeplove.community.common.core.type;

import lombok.Getter;

/**
 * "0=男,1=女,2=未知"
 */
@Getter
public enum Gender {
    male(0, "男"),
    female(1, "女"),
    unknow(2, "未知");

    private final int value;
    private final String description;

    Gender(int value, String description) {
        this.value = value;
        this.description = description;
    }
}
