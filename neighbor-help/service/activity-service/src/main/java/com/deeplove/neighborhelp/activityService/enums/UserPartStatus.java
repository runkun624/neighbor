package com.deeplove.neighborhelp.activityService.enums;

import lombok.Getter;

/**
 * @author 邹璞
 * @className UserPartStatus
 * @description
 * @date 2025/3/27 上午1:01
 * @Version 1.0
 */
@Getter
public enum UserPartStatus {
	REGISTERED("registered"),
	CHECKED_IN("checked_in");

	private final String value;

	UserPartStatus(String value) {
		this.value = value;
	}

}
