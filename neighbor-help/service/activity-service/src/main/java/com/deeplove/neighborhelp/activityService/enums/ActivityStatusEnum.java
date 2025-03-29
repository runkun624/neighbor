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

	// 获取枚举对应的字符串值
	private final String value;

	// 私有构造方法，绑定枚举值与字符串
	ActivityStatusEnum(String value) {
		this.value = value;
	}

}
