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
	REGISTERED("registered", "已报名"),
	CHECKED_IN("checked_in","已参与"),
	UN_KNOWN("unknown","未知状态");

	private final String value;
	private final String description;

	UserPartStatus(String value, String description) {
		this.value = value;
		this.description = description;
	}
}
