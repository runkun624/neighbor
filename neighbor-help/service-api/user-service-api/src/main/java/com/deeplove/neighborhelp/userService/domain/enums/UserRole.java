package com.deeplove.neighborhelp.userService.domain.enums;

import lombok.Getter;

@Getter
public enum UserRole {
    USER(2l, "user");

    private final Long code;
    private final String info;

    UserRole(Long code, String info)
    {
        this.code = code;
        this.info = info;
    }
}
