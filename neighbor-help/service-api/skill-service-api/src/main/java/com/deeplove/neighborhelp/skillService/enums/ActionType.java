package com.deeplove.neighborhelp.skillService.enums;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/**
 * @author 邹璞
 * @className ActionType
 * @description
 * @date 2025/4/3 下午4:46
 * @Version 1.0
 */
@Getter
public enum ActionType {
	 CREATE("create"),
	 UPDATE("update"),
	DELETE("delete");

	private final String value;

	ActionType(String value) {
		this.value = value;
	}

}
