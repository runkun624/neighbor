package com.deeplove.neighborhelp.skillService.strategy.schedule;

import com.deeplove.neighborhelp.skillService.domain.dto.WorkScheduleDTO;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillSchedule;
import com.deeplove.neighborhelp.skillService.mapper.WorkerSkillScheduleMapper;

/**
 * @author 邹璞
 * @className ScheduleAction
 * @description
 * @date 2025/4/3 下午7:37
 * @Version 1.0
 */
public interface ScheduleAction {
	void executeOperation(Long skillId, WorkScheduleDTO scheduleDTO, WorkerSkillScheduleMapper scheduleMapper);
}
