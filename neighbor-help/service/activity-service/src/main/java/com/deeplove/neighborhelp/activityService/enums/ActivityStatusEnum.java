package com.deeplove.neighborhelp.activityService.enums;

import lombok.Getter;

/**
 * @author 邹璞
 * @className ActivityStatus
 * @description
 * @date 2025/3/27 上午12:53
 * @Version 1.0
 */

//常量类
@Getter
public enum ActivityStatusEnum {
	PUBLISHED("published"),
	STARTED("started"),
	ENDED("ended");

	private final String value;

	ActivityStatusEnum(String value) {
		this.value = value;
	}
}
