package com.deeplove.community.common.core.exceptionhandle.exceptions;

import com.deeplove.community.common.core.response.ApiResponse;
import lombok.Getter;

/**
 * @Author wangxinran1
 * @Date 2025/3/29 13:42
 **/
public class OrderOperateFailException extends RuntimeException {
    @Getter
    private ApiResponse errorInfo;
    public OrderOperateFailException(ApiResponse response) {
        this.errorInfo = response;
    }
}
