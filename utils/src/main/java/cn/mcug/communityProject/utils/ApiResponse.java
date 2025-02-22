package cn.mcug.communityProject.utils;

import cn.mcug.communityProject.utils.R;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Getter
public enum ApiResponse {
    /**
     * 全局响应码
     */
    SUCCESS(HttpStatus.OK, "00000", "成功"),

    /**
     * Authentic Service
     */
    USER_NOT_EXIST(HttpStatus.NOT_FOUND, "10001", "用户不存在"),
    ROLE_NOT_EXIST(HttpStatus.NOT_FOUND, "10002", "角色不存在"),
    PERMISSION_NOT_EXIST(HttpStatus.NOT_FOUND, "10003", "权限不存在"),
    ROLE_DELETED_FAILED(HttpStatus.BAD_REQUEST, "10004", "删除角色失败"),
    PERMISSION_DELETED_FAILED(HttpStatus.BAD_REQUEST, "10005", "删除权限失败"),

    /**
     * Phone Service
     */
    PHONE_CODE_NOT_EXPIRED(HttpStatus.BAD_REQUEST, "20001", "验证码未过期"),
    PHONE_CODE_WRONG(HttpStatus.BAD_REQUEST, "20002", "验证码错误");

    private HttpStatus httpCode;
    private String code;
    private String msg;

    ApiResponse(HttpStatus httpCode, String code, String msg) {
        this.httpCode = httpCode;
        this.code = code;
        this.msg = msg;
    }
}
