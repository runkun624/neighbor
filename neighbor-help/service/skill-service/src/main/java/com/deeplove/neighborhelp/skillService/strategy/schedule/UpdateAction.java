package com.deeplove.neighborhelp.skillService.strategy.schedule;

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

import java.time.LocalDateTime;

/**
 * @author 邹璞
 * @className UpdateAction
 * @description
 * @date 2025/4/3 下午7:59
 * @Version 1.0
 */
@Service
@RequiredArgsConstructor
public class UpdateAction implements ScheduleAction {
	@Override
	@Transactional(propagation = Propagation.MANDATORY)
	public void executeOperation(Long skillId, WorkScheduleDTO scheduleDTO, WorkerSkillScheduleMapper scheduleMapper) {
		WorkerSkillSchedule schedule = scheduleMapper.selectById(scheduleDTO.getSkillScheduleId());
		if (schedule == null || !schedule.getSkillId().equals(skillId)) {
			throw new SkillOperateFailException(ApiResponse.CHANGE_SKILL_FAILED);
		}
		LocalDateTime now = LocalDateTime.now();
		schedule.setDayOfWork(scheduleDTO.getDayOfWork())
				.setWorkStartTime(scheduleDTO.getWorkStartTime())
				.setWorkEndTime(scheduleDTO.getWorkEndTime())
				.setUpdateTime(now);
		if (scheduleMapper.updateById(schedule) <= 0) {
			throw new SkillOperateFailException(ApiResponse.CHANGE_SKILL_FAILED);
		}
	}
}
