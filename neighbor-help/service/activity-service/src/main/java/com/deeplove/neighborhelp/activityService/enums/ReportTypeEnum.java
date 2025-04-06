package com.deeplove.neighborhelp.activityService.enums;

import lombok.Getter;

/**
 * @author 邹璞
 * @className ReportTypeEnum
 * @description
 * @date 2025/4/6 下午5:10
 * @Version 1.0
 */
@Getter
public enum ReportTypeEnum {
	ACTIVITY_DETAIL("activity_detail"),
	ACTIVITY_ACTIVIST("activity_activist");

	private final String value;

	ReportTypeEnum(String value) {
		this.value = value;
	}

}
