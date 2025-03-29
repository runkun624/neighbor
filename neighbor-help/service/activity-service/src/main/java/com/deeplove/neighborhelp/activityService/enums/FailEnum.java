package com.deeplove.neighborhelp.activityService.enums;

import lombok.Getter;

/**
 * @author 邹璞
 * @className FailEnum
 * @description
 * @date 2025/3/29 下午2:08
 * @Version 1.0
 */
@Getter
public enum FailEnum {
	FAIL("fail");

	private final String value;

	FailEnum(String value) {
		this.value = value;
	}

}
