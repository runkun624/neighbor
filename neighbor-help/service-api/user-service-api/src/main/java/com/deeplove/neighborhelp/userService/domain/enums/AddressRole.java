package com.deeplove.neighborhelp.userService.domain.enums;

import lombok.Getter;

@Getter
public enum AddressRole {

    OWNER(1,"业主"),
    RENTER(2,"租户"),
    OTHER(3,"其他");
    private final Integer code;
    private final String info;

    AddressRole(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }
}
