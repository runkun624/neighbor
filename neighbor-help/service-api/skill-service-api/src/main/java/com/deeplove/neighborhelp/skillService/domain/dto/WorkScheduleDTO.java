package com.deeplove.neighborhelp.skillService.domain.dto;

import com.deeplove.neighborhelp.skillService.domain.query.WorkSchedule;

import com.deeplove.neighborhelp.skillService.enums.ActionType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

/**
 * @author 邹璞
 * @className WorkScheduleDTO
 * @description
 * @date 2025/4/3 下午4:48
 * @Version 1.0
 */
@Data
public class WorkScheduleDTO {
	private Long skillScheduleId;

	@NotNull(message = "操作类型不能为空")
	private String action;

	@NotNull(message = "工作日不能为空")
	private String dayOfWork;

	@JsonFormat(pattern = "HH:mm",timezone = "GMT+8")
	//@NotNull(message = "工作开始时间不能为空")
	private LocalTime workStartTime;

	@JsonFormat(pattern = "HH:mm" ,timezone = "GMT+8")
	//@NotNull(message = "工作结束时间不能为空")
	private LocalTime workEndTime;
}
