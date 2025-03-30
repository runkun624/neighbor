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

    // 1. 处理自定义业务异常
    @ExceptionHandler(OrderOperateFailException.class)
    public R handleOrderOperateFail(OrderOperateFailException ex) {
        log.warn("业务操作失败: code={}, msg={}", 400, ex.getMsg(), ex);
        return R.fail(500, ex.getMsg());
    }
}
