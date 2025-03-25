package com.deeplove.community.common.core.response;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


@Deprecated
/**
 * 接口统一返回格式
 * @param <T>
 */
public class R<T> extends ResponseEntity<R.ResponseBody<T>> {
    @Getter
    public static class ResponseBody<T> {
        private final String code;
        private final String message;
        private final T data;

        public ResponseBody(String code, String message, T data) {
            this.code = code;
            this.message = message;
            this.data = data;
        }

    }

    private R(ResponseBody<T> body, HttpStatus status) {
        super(body, status);
    }

    public static <T> R<T> fine() {
        return new R<>(
                new ResponseBody<>(ApiResponse.SUCCESS.getCode(), ApiResponse.SUCCESS.getMsg(), null),
                ApiResponse.SUCCESS.getHttpCode()
        );
    }

    public static <T> R<T> fine(T data) {
        return new R<>(
                new ResponseBody<>(ApiResponse.SUCCESS.getCode(), ApiResponse.SUCCESS.getMsg(), data),
                ApiResponse.SUCCESS.getHttpCode()
        );
    }

    public static <T> R<T> fine(ApiResponse apiResponse) {
        return new R<>(
                new ResponseBody<>(apiResponse.getCode(), apiResponse.getMsg(), null),
                apiResponse.getHttpCode()
        );
    }

    public static <T> R<T> fine(ApiResponse apiResponse, T data) {
        return new R<>(
                new ResponseBody<>(apiResponse.getCode(), apiResponse.getMsg(), data),
                apiResponse.getHttpCode()
        );
    }

    public static <T> R<T> bad(ApiResponse apiResponse) {
        return new R<>(
                new ResponseBody<>(apiResponse.getCode(), apiResponse.getMsg(), null),
                apiResponse.getHttpCode()
        );
    }

    public static <T> R<T> bad(ApiResponse apiResponse, T data) {
        return new R<>(
                new ResponseBody<>(apiResponse.getCode(), apiResponse.getMsg(), data),
                apiResponse.getHttpCode()
        );
    }
}
