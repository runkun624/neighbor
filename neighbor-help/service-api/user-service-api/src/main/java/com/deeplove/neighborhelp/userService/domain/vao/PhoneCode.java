package com.deeplove.neighborhelp.userService.domain.vao;

import lombok.Getter;

import java.util.UUID;

@Getter
public class PhoneCode {
    private final String code;

    public PhoneCode() {
        this.code = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
    }

}
