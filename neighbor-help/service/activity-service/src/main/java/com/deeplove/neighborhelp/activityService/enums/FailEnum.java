package com.deeplove.neighborhelp.activityService.enums;

/**
 * @author 邹璞
 * @className FailEnum
 * @description
 * @date 2025/3/29 下午2:08
 * @Version 1.0
 */
public enum FailEnum {
	FAIL("fail");

	private final String value;

	FailEnum(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}
}
