package com.deeplove.neighborhelp.skillService.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author 邹璞
 * @className WorkerSkillDetailVo
 * @description
 * @date 2025/4/2 下午8:51
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkerSkillDetailVo {
	private Long skillId;
	private Long tagId;
	private String tagName;
	private String description;
}
