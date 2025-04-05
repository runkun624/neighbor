package com.deeplove.neighborhelp.skillService.domain.query;

import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author 邹璞
 * @className SkillClassificationResult
 * @description
 * @date 2025/4/5 下午2:25
 * @Version 1.0
 */
@Data
@AllArgsConstructor
public class SkillClassificationResult {
	private List<WorkerSkillDetail> newSkills;
	private Map<Long, List<WorkSchedule>> schedulesToProcess;
}
