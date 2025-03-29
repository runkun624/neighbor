package com.deeplove.neighborhelp.activityService.enums;

import lombok.Getter;

/**
 * @author 邹璞
 * @className UserRole
 * @description
 * @date 2025/3/27 上午1:16
 * @Version 1.0
 */
@Getter
public enum UserRoleEnum {
	USER ("user"),
	WORKER("worker"),
	VILLAGE("village"),
	ORGANIZATION ("organization");
	private final String value;
	UserRoleEnum(String value) {
		this.value = value;
	}
}
