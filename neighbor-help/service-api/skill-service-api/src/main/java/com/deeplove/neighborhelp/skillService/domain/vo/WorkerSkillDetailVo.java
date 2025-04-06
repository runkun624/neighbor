package com.deeplove.neighborhelp.skillService.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.deeplove.neighborhelp.skillService.domain.query.WorkSchedule;
import lombok.Data;

import java.util.List;

/**
 * @author 邹璞
 * @className WorkerSkillDetailVo
 * @description
 * @date 2025/4/2 下午8:51
 * @Version 1.0
 */
@Data
public class WorkerSkillDetailVo {
	private Long skillId;
	private Long tagId;
	private String tagName;
	private String description;
	private List<WorkSchedule> workSchedule;
}
