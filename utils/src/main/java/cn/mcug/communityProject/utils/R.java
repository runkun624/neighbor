package cn.mcug.communityProject.utils;

import lombok.Data;
import org.springframework.http.ResponseEntity;

@Data
public class R<T> {
    private String code;
    private String msg;
    private T data;

    public R(String code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> R<T> success(T data) {
        return new R<>(ApiResponse.SUCCESS.getCode(), ApiResponse.SUCCESS.getMsg(), data);
    }

    public static <T> R<T> error(ApiResponse error, T data) {
        return new R<>(error.getCode(), error.getMsg(), data);
    }

    public ResponseEntity<R<T>> buildResponse() {
        return ResponseEntity.status(ApiResponse.valueOf(this.code).getHttpCode())
                .body(this);
    }

    public static <T> ResponseEntity<R<T>> buildResponse(ApiResponse apiResponse, T data) {
        return ResponseEntity.status(apiResponse.getHttpCode())
                .body(new R<>(apiResponse.getCode(), apiResponse.getMsg(), data));
    }
}
