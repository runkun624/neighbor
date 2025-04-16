package com.deeplove.neighborhelp.skillService.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillDetailDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillSchedule;
import com.deeplove.neighborhelp.skillService.domain.query.PageResult;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillDetailVo;
import com.deeplove.neighborhelp.skillService.enums.RedisKeyEnum;
import com.deeplove.neighborhelp.skillService.exceptionhandle.SkillOperateFailException;
import com.deeplove.neighborhelp.skillService.mapper.SkillTagMapper;
import com.deeplove.neighborhelp.skillService.mapper.WorkerSkillScheduleMapper;
import com.deeplove.neighborhelp.skillService.mapper.WorkerSkillDetailMapper;
import com.deeplove.neighborhelp.skillService.service.ISkillService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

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
	private final RedisTemplate<String, Object> jsonRedisTemplate;
	private final SkillTagMapper skillTagMapper;
	private final WorkerSkillDetailMapper workerSkillDetailMapper;

	@Override
	public R<PageResult<WorkerSkillDetailVo>> getWorkerSkillsList(Integer page, Integer size, String workerIdStr) {
		Long workerId = null;

			workerId = !Objects.equals(workerIdStr, "null") ? Long.parseLong(workerIdStr) : null;


		if (workerId == null) {
			workerId = StpUtil.getLoginIdAsLong();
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
						WorkerSkillDetail::getTagName,
						WorkerSkillDetail::getDescription
				);
		Page<WorkerSkillDetail> detailPage = workerSkillDetailMapper.selectPage(pageInfo, queryWrapper);
		// 移出排班信息后的设计
		List<WorkerSkillDetailVo> voList = detailPage.getRecords().stream()
				.map(detail -> {
					WorkerSkillDetailVo vo = new WorkerSkillDetailVo();
					vo.setSkillId(detail.getId());
					vo.setTagId(detail.getTagId());
					vo.setTagName(detail.getTagName());
					vo.setDescription(detail.getDescription());
					// 不再设置workSchedule字段
					return vo;
				})
				.toList();
		// 4. 构建分页结果
		PageResult<WorkerSkillDetailVo> result = new PageResult<>();
		result.setTotal(detailPage.getTotal());
		result.setRecords(voList);
		return R.ok(result);
	}


	@Transactional(rollbackFor = Exception.class)
	@Override
	public R<Void> updateWorkerSkill(Long skillId, SkillDetailDTO request) {
		try {
			Long userId = StpUtil.getLoginIdAsLong();
			// 2. 校验技能归属
			WorkerSkillDetail originalDetail = skillDetailMapper.selectOne(
					new LambdaQueryWrapper<WorkerSkillDetail>()
							.eq(WorkerSkillDetail::getId, skillId)
							.select(WorkerSkillDetail::getWorkerId,
									WorkerSkillDetail::getTagId,
									WorkerSkillDetail::getDescription)
			);
			// 2.1 技能不存在或不属于当前用户
			if (originalDetail == null || !originalDetail.getWorkerId().equals(userId)) {
				return R.fail("没有此skillId");
			}
			WorkerSkillDetail updateDetail = new WorkerSkillDetail();
			updateDetail.setId(skillId);
			boolean needsUpdate = false;
			// 4. 检查并验证标签信息
			if (request.getTagId() != null) {
				SkillTag skillTag = skillTagMapper.selectById(request.getTagId());
				if (skillTag == null|| skillTag.getDeleted() == 1) {
					return R.fail("标签不存在");
				}
				if (request.getTagName() == null || !request.getTagName().equals(skillTag.getTagName())) {
					return R.fail("用户无法修改标签名");
				}
				// 4.3 设置更新字段
				if (!request.getTagId().equals(originalDetail.getTagId())) {
					updateDetail.setTagId(request.getTagId());
					updateDetail.setTagName(skillTag.getTagName());
					needsUpdate = true;
				}
			}
			// 5. 检查description是否需要更新
			if (request.getDescription() != null
					&& !request.getDescription().equals(originalDetail.getDescription())) {
				updateDetail.setDescription(request.getDescription());
				needsUpdate = true;
			}
			if (needsUpdate) {
				updateDetail.setVersion(originalDetail.getVersion());
				if (skillDetailMapper.updateById(updateDetail) <= 0) {
					return R.fail(ApiResponse.CHANGE_SKILL_FAILED.getCode(), ApiResponse.CHANGE_SKILL_FAILED.getMsg());
				}
			}
			return R.ok();
		} catch (Exception e) {
			throw new SkillOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Void> createWorkerSkill(SkillDetailDTO request) {
		try {
			// 1. 获取当前用户ID
			Long userId = StpUtil.getLoginIdAsLong();
			// 2. 检查技能是否已存在（新增校验逻辑）
			boolean exists = workerSkillDetailMapper.exists(
					new LambdaQueryWrapper<WorkerSkillDetail>()
							.eq(WorkerSkillDetail::getWorkerId, userId)
							.eq(WorkerSkillDetail::getTagId, request.getTagId())
			);
			if (exists) {
				log.warn("技能已存在 userId:{}, tagId:{}", userId, request.getTagId());
				return R.fail(ApiResponse.SKILL_ALREADY_EXISTS.getCode(),
						ApiResponse.SKILL_ALREADY_EXISTS.getMsg());
			}
			// 3. 验证标签合法性
			SkillTag skillTag = skillTagMapper.selectById(request.getTagId());
			if (skillTag == null || skillTag.getDeleted() == 1) {
				log.warn("非法标签ID: {}", request.getTagId());
				return R.fail(ApiResponse.INVALID_TAG.getCode(),
						ApiResponse.INVALID_TAG.getMsg());
			}
			if (!skillTag.getTagName().equals(request.getTagName())) {
				log.warn("标签名称不匹配 tagId:{}, 请求名称:{}, 实际名称:{}",
						request.getTagId(), request.getTagName(), skillTag.getTagName());
				return R.fail(ApiResponse.INVALID_TAG.getCode(),
						ApiResponse.INVALID_TAG.getMsg());
			}
			// 4. 插入技能主信息
			WorkerSkillDetail skillDetail = new WorkerSkillDetail()
					.setWorkerId(userId)
					.setTagId(request.getTagId())
					.setTagName(skillTag.getTagName()) // 使用数据库中的标签名称
					.setDescription(request.getDescription());

			if (skillDetailMapper.insert(skillDetail) <= 0) {
				return R.fail(ApiResponse.CREATE_SKILL_FAILED.getCode(),
						ApiResponse.CREATE_SKILL_FAILED.getMsg());
			}
			return R.ok();
		} catch (Exception e) {
			log.error("创建技能异常 userId:{}", StpUtil.getLoginId(), e);
			throw new SkillOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Void> deleteWorkerSkill(Long skillId) {
		try {
			// 1. 删除关联的排班信息，（如果排班表worker_skill_schedule被删除,则不需要处理关联外键被删除情况）
			int scheduleDeleteCount = skillScheduleMapper.delete(
					new LambdaQueryWrapper<WorkerSkillSchedule>()
							.eq(WorkerSkillSchedule::getSkillId, skillId)
			);
			// 2. 删除技能主信息
			int detailDeleteCount = skillDetailMapper.deleteById(skillId);
			// 3. 验证删除结果
			if (detailDeleteCount == 0) {
				return R.fail(ApiResponse.DELETE_SKILL_FAILED.getCode(), ApiResponse.DELETE_SKILL_FAILED.getMsg());
			}
			return R.ok();
		} catch (Exception e) {
			log.error("删除技能时发生系统异常:  skillId: {}", skillId, e);
			throw new SkillOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
	}

	@Override
	public PageResult<TagVo> getSkillTags() {
		// 1. 检查tag_list:ids是否存在
		Set<Object> tagIds = jsonRedisTemplate.opsForSet().members(RedisKeyEnum.TAG_LIST_KEY.getValue());
		List<TagVo> tagList = new ArrayList<>();
		boolean cacheValid = true;
		if (!CollectionUtils.isEmpty(tagIds)) {
			// 2. 检查所有tag详情缓存是否完整
			for (Object id : tagIds) {
				String detailKey = RedisKeyEnum.TAG_NAME_KEY_PREFIX.getValue() + id;
				if (!Boolean.TRUE.equals(jsonRedisTemplate.hasKey(detailKey))) {
					cacheValid = false;
					break;
				}
				String tagName = (String) jsonRedisTemplate.opsForValue().get(detailKey);
				tagList.add(new TagVo(Long.parseLong(id.toString()), tagName));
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
				return R.fail(ApiResponse.SKILL_LIST_NOT_FOUND.getCode(), ApiResponse.SKILL_LIST_NOT_FOUND.getMsg());
			}
			return R.ok(WorkerSkillDetailVo.builder()
					.skillId(workerSkillDetail.getId())
					.tagId(workerSkillDetail.getTagId())
					.tagName(workerSkillDetail.getTagName())
					.description(workerSkillDetail.getDescription())
					.build());
		} catch (Exception e) {
			log.error("查询技能详情异常 skillId:{}", skillId, e);
			return null;
		}
	}


	private void updateRedisCache(List<SkillTag> dbTags, List<TagVo> tagList) {
		try {
			// 删除旧缓存（可选）
			jsonRedisTemplate.delete(RedisKeyEnum.TAG_LIST_KEY.getValue());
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
			jsonRedisTemplate.opsForSet().add(RedisKeyEnum.TAG_LIST_KEY.getValue(), newTagIds.toArray());
			jsonRedisTemplate.opsForValue().multiSet(tagDetailMap);
			// 设置过期时间（根据业务需求）
			jsonRedisTemplate.expire(RedisKeyEnum.TAG_LIST_KEY.getValue(), 1, TimeUnit.HOURS);
			tagDetailMap.keySet().forEach(k ->
					jsonRedisTemplate.expire(k, 1, TimeUnit.HOURS)
			);
		} catch (Exception e) {
			log.error("更新Redis缓存失败: {}", e.getMessage(), e);
			throw new SkillOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
	}
}
