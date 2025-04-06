package com.deeplove.neighborhelp.skillService.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author 邹璞
 * @className SkillRequestDTO
 * @description
 * @date 2025/4/3 下午4:47
 * @Version 1.0
 */
@Data
public class SkillUpdateDTO {
private Long tagId;

@NotBlank(message = "标签名称不能为空")
private String tagName;

private String description;

@NotNull(message = "工作时间表不能为空")
private List<WorkScheduleDTO> workSchedule;
}
