package com.deeplove.neighborhelp.skillService.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author 邹璞
 * @className SkillRequestDTO
 * @description
 * @date 2025/4/3 下午4:47
 * @Version 1.0
 */
@Data
public class SkillDetailDTO {
	private Long tagId;
	@NotBlank(message = "标签名称不能为空")
	private String tagName;
	private String description;
}
