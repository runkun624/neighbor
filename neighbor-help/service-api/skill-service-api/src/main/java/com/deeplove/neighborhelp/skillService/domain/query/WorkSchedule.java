package com.deeplove.neighborhelp.skillService.domain.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @author 邹璞
 * @className WorkSchedule
 * @description
 * @date 2025/4/2 下午8:50
 * @Version 1.0
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class WorkSchedule {
	@NotNull(message = "工作日不能为空")
	private String dayOfWork;
    // 和前端商量后这里可能需要传null值或特殊值
	@JsonFormat(pattern = "HH:mm",timezone = "GMT+8")
	//@NotNull(message = "开始时间不能为空")
	private LocalTime workStartTime;

	@JsonFormat(pattern = "HH:mm",timezone = "GMT+8")
	//@NotNull(message = "结束时间不能为空")
	private LocalTime workEndTime;
}
