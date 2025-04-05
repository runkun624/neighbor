package com.deeplove.neighborhelp.skillService.exceptionhandle;

import com.deeplove.community.common.core.response.ApiResponse;
import lombok.Getter;

/**
 * @author 邹璞
 * @className SkillOperateFailException
 * @description
 * @date 2025/4/3 下午4:27
 * @Version 1.0
 */
@Getter
public class SkillOperateFailException extends RuntimeException{
	private ApiResponse response;
	public SkillOperateFailException(ApiResponse response) {
		this.response = response;
	}
}
