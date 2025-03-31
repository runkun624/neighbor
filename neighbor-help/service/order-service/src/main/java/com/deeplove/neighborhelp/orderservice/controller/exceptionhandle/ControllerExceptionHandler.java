package com.deeplove.neighborhelp.orderservice.controller.exceptionhandle;

import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import static com.deeplove.community.common.core.response.ApiResponse.SYSTEM_ERROR;

/**
 * @Author wangxinran1
 * @Date 2025/3/29 13:37
 **/
@Slf4j
@ControllerAdvice
public class ControllerExceptionHandler {

    // 1. 处理自定义业务异常
    @ExceptionHandler(Exception.class)
    public R handleOrderOperateFail(Exception ex) {
        if (ex instanceof OrderOperateFailException operateFailException) {
            log.error("业务操作失败: ", operateFailException);
            return R.fail(operateFailException.getErrorInfo().getCode(),
                    operateFailException.getErrorInfo().getMsg());
        }

        log.error("handleOrderOperateFail: ", ex);
        return R.fail(SYSTEM_ERROR.getCode(), SYSTEM_ERROR.getMsg());
    }
}
