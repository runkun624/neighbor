package com.deeplove.neighborhelp.activityService.domain.dto;

import lombok.Data;

/**
 * @author 邹璞
 * @className UserBasicInfo
 * @description
 * @date 2025/4/8 下午1:42
 * @Version 1.0
 */
@Data
public class UserBasicInfo {
	private Long userId;  // 必须包含的关联字段
	private String userName;
}
