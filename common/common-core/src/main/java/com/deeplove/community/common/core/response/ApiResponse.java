package com.deeplove.community.common.core.response;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ApiResponse {
    /**
     * 全局响应码
     */
    SUCCESS(HttpStatus.OK, "00000", "响应成功"),
    /**
     * Authentic Service
     */
    SYSTEM_ERROR(HttpStatus.NOT_FOUND, "00001", "系统错误"),
    SMS_FAIL(HttpStatus.NOT_FOUND, "00002", "SMS服务发送错误"),
    INVALID_ACCESS(HttpStatus.NOT_FOUND, "10000", "凭证无效"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "20000", "用户未找到"),
    PHONE_VERIFY_LIMITED(HttpStatus.BAD_REQUEST, "20001", "手机号验证受限"),
    ACCOUNT_DELETE_UNFINISHED_ORDER(HttpStatus.BAD_REQUEST, "20002", "用户有未完成订单"),
    ACCOUNT_DELETE_UNWITHDRAW(HttpStatus.BAD_REQUEST, "20003", "用户有未体现余额"),

    /**
     * Order Service
     */
    ORDER_ACCEPTED(HttpStatus.OK, "30003", "订单已被邻工接取");


    private HttpStatus httpCode;
    private String code;
    private String msg;

    ApiResponse(HttpStatus httpCode, String code, String msg) {
        this.httpCode = httpCode;
        this.code = code;
        this.msg = msg;
    }
}
