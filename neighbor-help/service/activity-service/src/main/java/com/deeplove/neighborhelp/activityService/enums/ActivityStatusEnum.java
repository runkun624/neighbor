package com.deeplove.neighborhelp.activityService.enums;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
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
	ENDED("ended"),
	// 为了修改后的获取活动列表接口中status字段复用设置
	MY("my");

	private final String value;

	ActivityStatusEnum(String value) {
		this.value = value;
	}
}
