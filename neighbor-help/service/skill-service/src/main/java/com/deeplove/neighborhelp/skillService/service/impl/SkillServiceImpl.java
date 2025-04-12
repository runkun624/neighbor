package com.deeplove.neighborhelp.skillService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillUpdateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillSchedule;
import com.deeplove.neighborhelp.skillService.domain.query.PageResult;
import com.deeplove.neighborhelp.skillService.domain.query.WorkSchedule;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillDetailVo;
import com.deeplove.neighborhelp.skillService.enums.RedisKeyEnum;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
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
	private final RedisTemplate<String, Object> redisTemplate;
	private final SkillTagMapper skillTagMapper;
	private final WorkerSkillDetailMapper workerSkillDetailMapper;
	private final WorkerSkillScheduleMapper workerSkillScheduleMapper;

	@Override
	public R<PageResult<WorkerSkillDetailVo>> getWorkerSkillsList(Integer page, Integer size, Long workerId) {
		// 1. 参数校验
		if (workerId == null) {
			workerId = UserContextUtils.getCurrentUserId();
		}
		// 处理分页参数
		int currentPage = (page == null || page < 1) ? 1 : page;
		int pageSize = (size == null || size < 1 || size > 100) ? 10 : size;
		// 2. 分页查询worker_skill_detail表
		Page<WorkerSkillDetail> pageInfo = new Page<>(currentPage, pageSize);
		LambdaQueryWrapper<WorkerSkillDetail> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(WorkerSkillDetail::getWorkerId, workerId)
				.select(
						WorkerSkillDetail::getId,       // skillId
						WorkerSkillDetail::getTagId,
						WorkerSkillDetail::getTagName
				);
		Page<WorkerSkillDetail> detailPage = workerSkillDetailMapper.selectPage(pageInfo, queryWrapper);
		// 3. 提取skillId集合用于批量查询排班
		List<Long> skillIds = detailPage.getRecords().stream()
				.map(WorkerSkillDetail::getId)
				.collect(Collectors.toList());
		// 4. 批量查询排班信息并按skillId分组
		Map<Long, List<WorkerSkillSchedule>> scheduleMap;
		if (!CollectionUtils.isEmpty(skillIds)) {
			List<WorkerSkillSchedule> schedules = workerSkillScheduleMapper.selectList(
					new LambdaQueryWrapper<WorkerSkillSchedule>()
							.in(WorkerSkillSchedule::getSkillId, skillIds)
							.select(
									WorkerSkillSchedule::getSkillId,
									WorkerSkillSchedule::getDayOfWork,
									WorkerSkillSchedule::getWorkStartTime,
									WorkerSkillSchedule::getWorkEndTime
							)
			);
			scheduleMap = schedules.stream()
					.collect(Collectors.groupingBy(WorkerSkillSchedule::getSkillId));
		} else {
			scheduleMap = Collections.emptyMap();
		}
		// 5. 组装VO对象
		List<WorkerSkillDetailVo> voList = convertToWorkerSkillDetailVoList(detailPage.getRecords(), scheduleMap);
		// 6. 构建分页结果
		PageResult<WorkerSkillDetailVo> result = new PageResult<>();
		result.setTotal(detailPage.getTotal());
		result.setRecords(voList);
		return R.ok(result);
	}

	private List<WorkerSkillDetailVo> convertToWorkerSkillDetailVoList(
			List<WorkerSkillDetail> details,
			Map<Long, List<WorkerSkillSchedule>> scheduleMap) {
		return details.stream()
				.map(detail -> {
					WorkerSkillDetailVo vo = new WorkerSkillDetailVo();
					vo.setSkillId(detail.getId());
					vo.setTagId(detail.getTagId());
					vo.setTagName(detail.getTagName());

					// 转换排班信息
					List<WorkSchedule> schedules = scheduleMap
							.getOrDefault(detail.getId(), Collections.emptyList())
							.stream()
							.map(schedule -> {
								WorkSchedule ws = new WorkSchedule();
								ws.setDayOfWork(schedule.getDayOfWork());
								ws.setWorkStartTime(schedule.getWorkStartTime());
								ws.setWorkEndTime(schedule.getWorkEndTime());
								return ws;
							})
							.collect(Collectors.toList());

					vo.setWorkSchedule(schedules);
					return vo;
				})
				.collect(Collectors.toList());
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
			log.error("业务操作失败: {}", e.getMessage(), e);
			throw e;
		} catch (Exception e) {
			log.error("创建技能时发生系统异常: ", e);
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

	@Override
	public PageResult<TagVo> getSkillTags() {
		// 1. 检查tag_list:ids是否存在
		Set<Object> tagIds = redisTemplate.opsForSet().members(RedisKeyEnum.TAG_LIST_KEY.getValue());
		List<TagVo> tagList = new ArrayList<>();
		boolean cacheValid = true;
		if (!CollectionUtils.isEmpty(tagIds)) {
			// 2. 检查所有tag详情缓存是否完整
			for (Object id : tagIds) {
				String detailKey = RedisKeyEnum.TAG_NAME_KEY_PREFIX.getValue() + id;
				if (!Boolean.TRUE.equals(redisTemplate.hasKey(detailKey))) {
					cacheValid = false;
					break;
				}
				String tagName = (String) redisTemplate.opsForValue().get(detailKey);
				tagList.add(new TagVo(Long.parseLong(id.toString()), tagName));
				//tagList.add(new TagVo(Long.valueOf(id.toString()), tagName));
			}
		} else {
			cacheValid = false;
		}
		// 3. 缓存命中且完整，直接返回
		if (cacheValid && !tagList.isEmpty()) {
			return new PageResult<>((long) tagList.size(), tagList);
		}
		// 4. 缓存不完整或不存在，查询数据库
		List<SkillTag> dbTags = skillTagMapper.selectList(
				new LambdaQueryWrapper<SkillTag>()
						.select(SkillTag::getId, SkillTag::getTagName)
						.eq(SkillTag::getDeleted, 0)
		);
		// 5. 更新Redis缓存
		if (!CollectionUtils.isEmpty(dbTags)) {
			updateRedisCache(dbTags, tagList);
		}
		return new PageResult<>((long) tagList.size(), tagList);
	}

	@Override
	public R<WorkerSkillDetailVo> getWorkerSkillDetailBySkillId(Long skillId) {
		try {
			// 1. 参数校验
			if (skillId == null || skillId <= 0) {
				throw new IllegalArgumentException("非法的状态参数: " + skillId);
			}
			WorkerSkillDetail workerSkillDetail = skillDetailMapper.selectOne(
					new LambdaQueryWrapper<WorkerSkillDetail>()
							.eq(WorkerSkillDetail::getId, skillId)
							.select(
									WorkerSkillDetail::getTagId,
									WorkerSkillDetail::getTagName,
									WorkerSkillDetail::getDescription
							)
			);
			if (workerSkillDetail == null) {
				throw new SkillOperateFailException(ApiResponse.SKILL_LIST_NOT_FOUND);
			}
			List<WorkerSkillSchedule> schedules = skillScheduleMapper.selectList(
					new LambdaQueryWrapper<WorkerSkillSchedule>()
							.eq(WorkerSkillSchedule::getSkillId, skillId)
							.select(
									WorkerSkillSchedule::getId,
									WorkerSkillSchedule::getDayOfWork,
									WorkerSkillSchedule::getWorkStartTime,
									WorkerSkillSchedule::getWorkEndTime
							)
			);
			WorkerSkillDetailVo detailVo = new WorkerSkillDetailVo();
			detailVo.setSkillId(workerSkillDetail.getId());
			detailVo.setTagId(workerSkillDetail.getTagId());
			detailVo.setTagName(workerSkillDetail.getTagName());
			detailVo.setDescription(workerSkillDetail.getDescription());
			List<WorkSchedule> scheduleList = schedules.stream()
					.map(schedule -> new WorkSchedule()
							.setDayOfWork(schedule.getDayOfWork())
							.setWorkStartTime(schedule.getWorkStartTime())
							.setWorkEndTime(schedule.getWorkEndTime())
					)
					.collect(Collectors.toList());
			detailVo.setWorkSchedule(scheduleList);
			return R.ok(detailVo);
		} catch (Exception e) {
			log.error("查询技能详情异常 skillId:{}", skillId, e);
			return null;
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
		entities.forEach(e -> log.info("Insert entity: {}", e));
		if (!skillScheduleMapper.insertBatch(entities)) {
			throw new SkillOperateFailException(ApiResponse.CREATE_SKILL_FAILED);
		}
	}

	private void updateRedisCache(List<SkillTag> dbTags, List<TagVo> tagList) {
		try {
			// 删除旧缓存（可选）
			redisTemplate.delete(RedisKeyEnum.TAG_LIST_KEY.getValue());
			// 准备缓存数据
			Map<String, Object> tagDetailMap = new HashMap<>();
			Set<Object> newTagIds = new HashSet<>();
			for (SkillTag tag : dbTags) {
				String detailKey = RedisKeyEnum.TAG_NAME_KEY_PREFIX.getValue() + tag.getId();
				tagDetailMap.put(detailKey, tag.getTagName());
				newTagIds.add(tag.getId().toString());
				tagList.add(new TagVo(tag.getId(), tag.getTagName()));
			}
			// 批量写入缓存
			redisTemplate.opsForSet().add(RedisKeyEnum.TAG_LIST_KEY.getValue(), newTagIds.toArray());
			redisTemplate.opsForValue().multiSet(tagDetailMap);
			// 设置过期时间（根据业务需求）
			redisTemplate.expire(RedisKeyEnum.TAG_LIST_KEY.getValue(), 1, TimeUnit.HOURS);
			tagDetailMap.keySet().forEach(k ->
					redisTemplate.expire(k, 1, TimeUnit.HOURS)
			);
		} catch (Exception e) {
			log.error("更新Redis缓存失败: {}", e.getMessage(), e);
			throw new SkillOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
	}
}
