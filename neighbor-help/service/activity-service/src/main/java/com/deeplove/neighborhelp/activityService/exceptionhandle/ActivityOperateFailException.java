package com.deeplove.neighborhelp.activityService.exceptionhandle;

import com.deeplove.community.common.core.response.ApiResponse;
import lombok.Getter;

/**
 * @author 邹璞
 * @className ActivityOperateFailException
 * @description
 * @date 2025/4/2 上午11:51
 * @Version 1.0
 */
@Getter
public class ActivityOperateFailException extends RuntimeException{
	private ApiResponse response;

	public ActivityOperateFailException(ApiResponse response) {
		this.response = response;
	}

}
