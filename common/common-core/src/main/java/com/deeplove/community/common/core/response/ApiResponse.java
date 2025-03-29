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
    PUBLISH_ACTIVITY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D0001", "发布活动失败"),
    STARTED_ACTIVITY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D0003", "活动状态修改失败"),
    PUBLISH_REPORT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D0005", "发布简报失败"),
    REGISTER_ACTIVITY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D0007", "报名状态修改失败"),
    NO_REGISTERATION(HttpStatus.INTERNAL_SERVER_ERROR, "0D0009", "用户未报名"),
    DUPLICATE_CKECK(HttpStatus.INTERNAL_SERVER_ERROR, "0D000A", "用户重复签到"),
    CKECK_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D000B", "签到失败"),
    COMMENT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D000C", "点评失败"),
    DUPLICATE_SUGGESTION(HttpStatus.INTERNAL_SERVER_ERROR, "0D000F", "用户重复建议"),
    SUGGEST_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D000D", "提交建议失败"),
    FILE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D000E", "文件下载失败");





    SYSTEM_ERROR(HttpStatus.NOT_FOUND, "000001", "系统错误"),
    SMS_FAIL(HttpStatus.NOT_FOUND, "000002", "SMS服务发送错误"),
    INVAILD_PARAMETER(HttpStatus.NOT_FOUND, "000003", "参数不合法"),
    INVALID_ACCESS(HttpStatus.NOT_FOUND, "010000", "凭证无效"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "020000", "用户未找到"),
    PHONE_VERIFY_LIMITED(HttpStatus.BAD_REQUEST, "020001", "手机号验证码达到限制"),
    ACCOUNT_DELETE_UNFINISHED_ORDER(HttpStatus.BAD_REQUEST, "020002", "用户有未完成订单"),
    ACCOUNT_DELETE_UNWITHDRAW(HttpStatus.BAD_REQUEST, "020003", "用户有未体现余额");

    private HttpStatus httpCode;
    private String code;
    private String msg;

    ApiResponse(HttpStatus httpCode, String code, String msg) {
        this.httpCode = httpCode;
        this.code = code;
        this.msg = msg;
    }
}
