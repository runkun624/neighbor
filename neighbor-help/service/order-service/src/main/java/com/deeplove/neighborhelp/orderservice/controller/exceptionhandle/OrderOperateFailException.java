package com.deeplove.neighborhelp.orderservice.controller.exceptionhandle;

import lombok.Getter;

/**
 * @Author wangxinran1
 * @Date 2025/3/29 13:42
 **/
public class OrderOperateFailException extends RuntimeException {
    @Getter
    private String msg;
    public OrderOperateFailException(String msg) {
        this.msg = msg;
    }
}
