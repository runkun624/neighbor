package com.deeplove.neighborhelp.userService.domain.enums;

import lombok.Getter;

/**
 * 用户性别
 */
@Getter
public enum Gender
{
    FEMALE("0", "女性"), MALE("1", "男性"), UNDETERMINED("2", "待定");

    private final String code;
    private final String info;

    Gender(String code, String info)
    {
        this.code = code;
        this.info = info;
    }

}

