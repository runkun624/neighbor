package com.deeplove.neighborhelp.skillService.enums;

import lombok.Getter;

/**
 * @author 邹璞
 * @className RedisKeyEnum
 * @description
 * @date 2025/4/5 上午10:40
 * @Version 1.0
 */
@Getter
public enum RedisKeyEnum {
	TAG_LIST_KEY("tag_list:ids"),
	TAG_NAME_KEY_PREFIX("tag:");

	private final String value;

	RedisKeyEnum(String value) {
		this.value = value;
	}
}
