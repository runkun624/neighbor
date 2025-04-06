package com.deeplove.neighborhelp.skillService.exceptionhandle;

import com.deeplove.community.common.core.response.ApiResponse;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author 邹璞
 * @className SkillExceptionHandler
 * @description
 * @date 2025/4/3 下午4:28
 * @Version 1.0
 */
@Slf4j
@RestControllerAdvice
public class SkillExceptionHandler {
	@ExceptionHandler(Exception.class)
	public R handleException(Exception ex) {
		if (ex instanceof SkillOperateFailException skillEx) {
			log.error("业务异常: ", ex);
			return R.fail(skillEx.getResponse().getCode(), skillEx.getResponse().getMsg());
		}
		log.error("系统异常: ", ex);
		return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
	}
}
