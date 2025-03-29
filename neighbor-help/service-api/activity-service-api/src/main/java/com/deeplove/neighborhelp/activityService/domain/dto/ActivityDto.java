package com.deeplove.neighborhelp.activityService.domain.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author 邹璞
 * @className Activity
 * @description
 * @date 2025/3/27 下午12:20
 * @Version 1.0
 */
@Data
public class ActivityDto {
	private String title;

	private String description;

	private String location;

	private String villageCode;

	private String invitees;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
	private LocalDateTime startTime;

	private Integer predictDuration; // 预期时间、单位：分钟

	private Integer registrationDeadline; // 报名截止时间、单位：分钟（相对于开始时间）

	private String picture;

}
