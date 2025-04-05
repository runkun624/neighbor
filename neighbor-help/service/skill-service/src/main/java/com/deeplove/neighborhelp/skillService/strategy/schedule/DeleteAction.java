package com.deeplove.neighborhelp.skillService.strategy.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.skillService.domain.dto.WorkScheduleDTO;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillSchedule;
import com.deeplove.neighborhelp.skillService.exceptionhandle.SkillOperateFailException;
import com.deeplove.neighborhelp.skillService.mapper.WorkerSkillScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author 邹璞
 * @className DeleteAction
 * @description
 * @date 2025/4/3 下午8:00
 * @Version 1.0
 */
@Service
@RequiredArgsConstructor
public class DeleteAction implements ScheduleAction{
	@Override
	@Transactional(propagation = Propagation.MANDATORY)
	public void executeOperation(Long skillId, WorkScheduleDTO scheduleDTO, WorkerSkillScheduleMapper scheduleMapper) {
		int affectedRows = scheduleMapper.delete(new LambdaQueryWrapper<WorkerSkillSchedule>()
				.eq(WorkerSkillSchedule::getId, scheduleDTO.getSkillScheduleId())
				.eq(WorkerSkillSchedule::getSkillId, skillId));
		if (affectedRows <= 0) {
			throw new SkillOperateFailException(ApiResponse.CHANGE_SKILL_FAILED);
		}
	}
}
