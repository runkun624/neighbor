package com.deeplove.neighborhelp.skillService.domain.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.time.LocalTime;

/**
 * @author 邹璞
 * @className ScheduleKey
 * @description
 * @date 2025/4/5 下午12:43
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class ScheduleKey {
	//private Long skillId;
	private String dayOfWork;

	@JsonFormat(pattern = "HH:mm",timezone = "GMT+8")
	private LocalTime workStartTime;

	@JsonFormat(pattern = "HH:mm",timezone = "GMT+8")
	private LocalTime workEndTime;
}
