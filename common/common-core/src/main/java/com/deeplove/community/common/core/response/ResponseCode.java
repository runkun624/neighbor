package com.deeplove.community.common.core.response;

import lombok.Getter;

@Getter
public class ResponseCode {
    private final String code;
    private final String msg;

    protected ResponseCode(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}