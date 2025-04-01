package com.deeplove.community.common.core.response;

import lombok.Getter;

@Getter
public class BaseResponseCode {
    /**
     * 全局响应码
     */
    public static final ResponseCode SUCCESS = new ResponseCode("00000", "响应成功");

    public static final ResponseCode BAD_REQUEST = new ResponseCode("00001", "未定义错误");

    /**
     * Authentic Service
     */
    public static final ResponseCode SYSTEM_ERROR = new ResponseCode("00002", "系统错误");
    public static final ResponseCode SMS_FAIL = new ResponseCode("00003", "SMS服务发送错误");
    public static final ResponseCode INVALID_ACCESS = new ResponseCode("10000", "凭证无效");
    public static final ResponseCode USER_NOT_FOUND = new ResponseCode("20000", "用户未找到");
    public static final ResponseCode PHONE_VERIFY_LIMITED = new ResponseCode("20001", "手机号验证受限");
    public static final ResponseCode ACCOUNT_DELETE_UNFINISHED_ORDER = new ResponseCode("20002", "用户有未完成订单");
    public static final ResponseCode ACCOUNT_DELETE_UNWITHDRAW = new ResponseCode("20003", "用户有未体现余额");
    public static final ResponseCode USER_NOT_EXIST = new ResponseCode("20004", "用户不存在");
}
