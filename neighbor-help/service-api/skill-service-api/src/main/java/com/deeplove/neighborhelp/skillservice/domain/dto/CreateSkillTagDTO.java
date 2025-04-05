package com.deeplove.neighborhelp.skillService.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author 邹璞
 * @className CreateSkillTagDTO
 * @description
 * @date 2025/4/3 下午5:08
 * @Version 1.0
 */
@Data
public class CreateSkillTagDTO {
	@NotEmpty(message = "标签列表不能为空")
	@NotNull(message = "标签列表不能为null")
	private List<TagCreateItem> list;

	@Data
	public static class TagCreateItem {
		@NotBlank(message = "标签名称不能为空")
		private String tagName;
	}
}
