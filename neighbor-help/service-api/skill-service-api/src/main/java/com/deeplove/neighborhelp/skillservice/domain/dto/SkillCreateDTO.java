package com.deeplove.neighborhelp.skillService.domain.dto;

import com.deeplove.neighborhelp.skillService.domain.query.WorkSchedule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author 邹璞
 * @className SkillCreateDTO
 * @description
 * @date 2025/4/3 下午4:59
 * @Version 1.0
 */
@Data
public class SkillCreateDTO {
	private Long tagId;

	@NotBlank(message = "标签名称不能为空")
	private String tagName;

	private String description;

	@Valid
	@NotNull(message = "工作时间表不能为空")
	private List<WorkSchedule> workSchedule;
}
