package com.deeplove.neighborhelp.orderservice.controller.exceptionhandle;

import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * @Author wangxinran1
 * @Date 2025/3/29 13:37
 **/
@Slf4j
@ControllerAdvice
public class ControllerExceptionHandler {
    private static final String DEAFULT_ERROR_MSG = "unknow exception";
    @ExceptionHandler(Exception.class)
    public R handleOrderNotFound(Exception ex) {
        if (ex instanceof OrderOperateFailException orderOperateFailException) {
            return R.fail(orderOperateFailException.getMsg());
        }
        log.error(DEAFULT_ERROR_MSG, ex);
        return R.fail(DEAFULT_ERROR_MSG);
    }
}
