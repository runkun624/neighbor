package com.deeplove.neighborhelp.activityService.exceptionhandle;

import com.deeplove.community.common.core.response.ApiResponse;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * @author 邹璞
 * @className ControllerExceptionHandler
 * @description
 * @date 2025/4/2 上午11:53
 * @Version 1.0
 */
@Slf4j
@ControllerAdvice
public class ControllerExceptionHandler {
	@ExceptionHandler(Exception.class)
	public R handleException(Exception ex) {
		if (ex instanceof ActivityOperateFailException activityEx) {
			log.error("业务异常: ", ex);
			return R.fail(activityEx.getResponse().getCode(), activityEx.getResponse().getMsg());
		}
		log.error("系统异常: ", ex);
		return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
	}
}
