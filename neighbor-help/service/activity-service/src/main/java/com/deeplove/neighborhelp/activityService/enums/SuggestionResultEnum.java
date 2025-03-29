package com.deeplove.neighborhelp.activityService.enums;

import lombok.Getter;

/**
 * @author 邹璞
 * @className SuggestSuccessAndFail
 * @description
 * @date 2025/3/27 下午9:09
 * @Version 1.0
 */
@Getter
public enum SuggestionResultEnum {
	SUGGEST_FAILED("suggest_failed"),
	DUPLICATE_SUGGESTION("duplicate_suggestion"),
	SUGGEST_SUCCESS("suggest_success");

	// 获取枚举对应的字符串值
	private final String value;

	// 私有构造函数
	SuggestionResultEnum(String value) {
		this.value = value;
	}

}
