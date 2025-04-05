package com.deeplove.neighborhelp.skillService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.skillService.domain.dto.CreateSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillUpdateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillSchedule;
import com.deeplove.neighborhelp.skillService.domain.query.PageResult;
import com.deeplove.neighborhelp.skillService.domain.query.WorkSchedule;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillDetailVo;
import com.deeplove.neighborhelp.skillService.exceptionhandle.SkillOperateFailException;
import com.deeplove.neighborhelp.skillService.mapper.SkillTagMapper;
import com.deeplove.neighborhelp.skillService.mapper.WorkerSkillScheduleMapper;
import com.deeplove.neighborhelp.skillService.mapper.WorkerSkillDetailMapper;
import com.deeplove.neighborhelp.skillService.service.ISkillService;
import com.deeplove.neighborhelp.skillService.strategy.schedule.ScheduleAction;
import com.deeplove.neighborhelp.skillService.strategy.schedule.ScheduleOperationContext;
import com.deeplove.neighborhelp.skillService.util.UserContextUtils;
import com.ruoyi.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author 邹璞
 * @className SkillService
 * @description
 * @date 2025/4/2 下午9:16
 * @Version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SkillServiceImpl extends ServiceImpl<WorkerSkillDetailMapper, WorkerSkillDetail> implements ISkillService {
	private final WorkerSkillDetailMapper skillDetailMapper;
	private final WorkerSkillScheduleMapper skillScheduleMapper;
	private final ScheduleOperationContext operationContext;
	private final SkillTagMapper tagMapper;
	private final RedisTemplate<String, Object> redisTemplate;

	@Override
	public R<PageResult<WorkerSkillDetailVo>> getWorkerSkillsList(Page<WorkerSkillDetail> page, Long workerId) {
		//TODO 修改分页查询逻辑
		//1. 处理workerId逻辑
		if (workerId == null) {
			workerId = UserContextUtils.getCurrentUserId(); // 假设StpUtils已实现
		}

		// 2. 创建分页对象

		// 3. 查询技能详情分页数据
		LambdaQueryWrapper<WorkerSkillDetail> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(WorkerSkillDetail::getWorkerId, workerId);
		Page<WorkerSkillDetail> detailPage = skillDetailMapper.selectPage(page, queryWrapper);

		if (detailPage.getRecords().isEmpty()) {
			throw new SkillOperateFailException(ApiResponse.SKILL_LIST_NOT_FOUND);
		}

		// 4. 提取所有skillId用于批量查询排班
		List<Long> skillIds = detailPage.getRecords().stream()
				.map(WorkerSkillDetail::getId)
				.collect(Collectors.toList());

		// 5. 批量查询排班数据并按skillId分组
		LambdaQueryWrapper<WorkerSkillSchedule> scheduleQuery = new LambdaQueryWrapper<>();
		scheduleQuery.in(WorkerSkillSchedule::getSkillId, skillIds);
		List<WorkerSkillSchedule> schedules = skillScheduleMapper.selectList(scheduleQuery);
		Map<Long, List<WorkSchedule>> scheduleMap = schedules.stream()
				.collect(Collectors.groupingBy(
						WorkerSkillSchedule::getSkillId,
						Collectors.mapping(this::convertToWorkSchedule, Collectors.toList())
				));

		// 6. 转换VO并填充排班数据
		List<WorkerSkillDetailVo> voList = detailPage.getRecords().stream().map(detail -> {
			WorkerSkillDetailVo vo = new WorkerSkillDetailVo();
			BeanUtils.copyProperties(detail, vo);
			vo.setSkillId(detail.getId()); // 设置skillId
			vo.setWorkSchedule(scheduleMap.getOrDefault(detail.getId(), Collections.emptyList()));
			return vo;
		}).collect(Collectors.toList());

		// 7. 构造分页结果
		PageResult<WorkerSkillDetailVo> pageResult = new PageResult<>(
				detailPage.getTotal(),
				voList
		);

		return R.ok(pageResult);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public R<Void> updateWorkerSkill(Long skillId, SkillUpdateDTO request) {
		try {
			// 1. 获取当前用户ID
			Long userId = UserContextUtils.getCurrentUserId();
			// 2. 校验技能归属
			WorkerSkillDetail skillDetail = skillDetailMapper.selectOne(new LambdaQueryWrapper<WorkerSkillDetail>()
					.eq(WorkerSkillDetail::getId, skillId)
					.eq(WorkerSkillDetail::getWorkerId, userId)
					.last("for update")); // 悲观锁确保数据一致性
			if (skillDetail == null) {
				throw new SkillOperateFailException(ApiResponse.CHANGE_SKILL_FAILED);
			}
			// 3. 更新技能基本信息（带乐观锁）
			BeanUtils.copyProperties(request, skillDetail);
			skillDetail.setWorkerId(userId);
			skillDetail.setVersion(skillDetail.getVersion()); // MyBatis-Plus乐观锁
			if (skillDetailMapper.updateById(skillDetail) <= 0) {
				throw new SkillOperateFailException(ApiResponse.CHANGE_SKILL_FAILED);
			}
			// 4. 处理排班操作
			request.getWorkSchedule().forEach(scheduleDTO -> {
				ScheduleAction strategy = operationContext.getStrategy(scheduleDTO.getAction());
				strategy.executeOperation(skillId, scheduleDTO, skillScheduleMapper);
			});
			return R.ok();
		} catch (SkillOperateFailException e) {
			throw new SkillOperateFailException(ApiResponse.CHANGE_SKILL_FAILED);
		} catch (Exception e) {
			throw new SkillOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Void> createWorkerSkill(SkillCreateDTO request) {
		try {
			// 1. 获取当前用户ID
			Long userId = UserContextUtils.getCurrentUserId();
			// 2. 插入技能主信息
			WorkerSkillDetail skillDetail = new WorkerSkillDetail()
					.setWorkerId(userId)
					.setTagId(request.getTagId())
					.setTagName(request.getTagName())
					.setDescription(request.getDescription());
			if (skillDetailMapper.insert(skillDetail) <= 0) {
				throw new SkillOperateFailException(ApiResponse.CREATE_SKILL_FAILED);
			}
			// 3. 获取生成的skillId
			Long skillId = skillDetail.getId();
			//4.处理排班信息
			batchInsertSchedules(skillId, request.getWorkSchedule());
			return R.ok();
		} catch (SkillOperateFailException e) {
			throw e;
		} catch (Exception e) {
			throw new SkillOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Void> deleteWorkerSkill(Long skillId) {
		try {
			// 1. 删除关联的排班信息
			int scheduleDeleteCount = skillScheduleMapper.delete(
					new LambdaQueryWrapper<WorkerSkillSchedule>()
							.eq(WorkerSkillSchedule::getSkillId, skillId)
			);
			// 2. 删除技能主信息
			int detailDeleteCount = skillDetailMapper.deleteById(skillId);
			// 3. 验证删除结果
			if (detailDeleteCount == 0) {
				throw new SkillOperateFailException(ApiResponse.DELETE_SKILL_FAILED);
			}
			return R.ok();
		} catch (Exception e) {
			log.error("删除技能失败 skillId: {}", skillId, e);
			throw new SkillOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
	}

	private void batchInsertSchedules(Long skillId, List<WorkSchedule> schedules) {
		List<WorkerSkillSchedule> entities = schedules.stream()
				.map(dto -> new WorkerSkillSchedule()
						.setSkillId(skillId)
						.setDayOfWork(dto.getDayOfWork())
						.setWorkStartTime(dto.getWorkStartTime())
						.setWorkEndTime(dto.getWorkEndTime()))
				.collect(Collectors.toList());

		if (!skillScheduleMapper.insertBatch(entities)) {
			throw new SkillOperateFailException(ApiResponse.CREATE_SKILL_FAILED);
		}
	}

	private WorkSchedule convertToWorkSchedule(WorkerSkillSchedule schedule) {
		WorkSchedule ws = new WorkSchedule();
		ws.setDayOfWork(schedule.getDayOfWork());
		ws.setWorkStartTime(schedule.getWorkStartTime());
		ws.setWorkEndTime(schedule.getWorkEndTime());
		return ws;
	}
}
