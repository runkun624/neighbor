package com.deeplove.neighborhelp.skillService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillSchedule;
import com.deeplove.neighborhelp.skillService.domain.query.ScheduleKey;
import com.deeplove.neighborhelp.skillService.domain.query.SkillClassificationResult;
import com.deeplove.neighborhelp.skillService.domain.query.WorkSchedule;
import com.deeplove.neighborhelp.skillService.domain.vo.TagListVo;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.exceptionhandle.SkillOperateFailException;
import com.deeplove.neighborhelp.skillService.mapper.SkillTagMapper;
import com.deeplove.neighborhelp.skillService.mapper.WorkerSkillDetailMapper;
import com.deeplove.neighborhelp.skillService.mapper.WorkerSkillScheduleMapper;
import com.deeplove.neighborhelp.skillService.service.ITagService;
import com.deeplove.neighborhelp.skillService.service.IWorkerSkillService;
import com.deeplove.neighborhelp.skillService.util.UserContextUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.deeplove.neighborhelp.skillService.enums.RedisKeyEnum;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author 邹璞
 * @className WorkerSkillServiceImpl
 * @description
 * @date 2025/4/2 下午7:41
 * @Version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WorkerSkillServiceImpl extends ServiceImpl<WorkerSkillDetailMapper, WorkerSkillDetail> implements IWorkerSkillService {

	private final WorkerSkillDetailMapper workerSkillMapper;
	private final WorkerSkillScheduleMapper workerSkillScheduleMapper;
	private final WorkerSkillDetailMapper workerSkillDetailMapper;
	private final RedisTemplate<String, Object> redisTemplate;
	private final SkillTagMapper skillTagMapper;
	private final ITagService tagService;
	private final RedisTemplate<String, String> stringStringRedisTemplate;
	private final RedisTemplate<String, Object> jsonRedisTemplate;

	@Override
	public R<List<TagVo>> getSkillsByUserId(Long userId) {
		// 参数校验
		if (userId == null) {
			userId = UserContextUtils.getCurrentUserId();
		}
		// 仅查询 tagName
		LambdaQueryWrapper<WorkerSkillDetail> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(WorkerSkillDetail::getWorkerId, userId)
				.select(WorkerSkillDetail::getTagName);
		List<WorkerSkillDetail> detailList = workerSkillDetailMapper.selectList(queryWrapper);

		// 转换为仅含 name 的 VO
		List<TagVo> voList = detailList.stream()
				.map(detail -> {
					TagVo vo = new TagVo();
					vo.setTagName(detail.getTagName());
					vo.setTagId(detail.getTagId());
					return vo;
				})
				.collect(Collectors.toList());

		return R.ok(voList);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Boolean> appendSkillById(Long userId, Set<Long> tagIds) {
		// 1. 参数校验
		if (userId == null||CollectionUtils.isEmpty(tagIds)) {
			throw new IllegalArgumentException("参数为空");
		}
		// 2. 查询用户已有技能（根据workerId和tagId）
		Map<Long, WorkerSkillDetail> existingSkillsMap = this.list(
				new LambdaQueryWrapper<WorkerSkillDetail>()
						.eq(WorkerSkillDetail::getWorkerId, userId)
						.in(WorkerSkillDetail::getTagId, tagIds)
		).stream().collect(Collectors.toMap(WorkerSkillDetail::getTagId, Function.identity()));
		// 3. 过滤出需要新增的tagIds
		List<Long> newTagIds = tagIds.stream()
				.filter(tagId -> !existingSkillsMap.containsKey(tagId))
				.collect(Collectors.toList());

		// 4. 批量查询标签名称（根据tagIds）
		Map<Long, String> tagNameMap = tagService.getTagNamesByIds(newTagIds); // 需实现此方法
		// 5. 生成新技能列表（使用标签名称作为描述）
		List<WorkerSkillDetail> newSkills = newTagIds.stream()
				.map(tagId -> {
					WorkerSkillDetail detail = new WorkerSkillDetail();
					detail.setWorkerId(userId);
					detail.setTagId(tagId);
					String tagName = tagNameMap.getOrDefault(tagId, "默认技能");
					detail.setTagName(tagName);
					detail.setDescription(tagName);
					return detail;
				})
				.collect(Collectors.toList());
		// 6. 批量插入新技能
		if (!newSkills.isEmpty()) {
			this.saveBatch(newSkills);
		}
		// 7. 为每个新技能生成默认排班（每个技能仅一个排班）
		List<WorkerSkillSchedule> schedulesToInsert = newSkills.stream()
				.map(skill -> {
					WorkerSkillSchedule schedule = new WorkerSkillSchedule();
					schedule.setSkillId(skill.getId());
					schedule.setDayOfWork("工作日"); // 默认排班时间
					schedule.setWorkStartTime(null);
					schedule.setWorkEndTime(null);
					return schedule;
				})
				.collect(Collectors.toList());
		// 8. 批量插入排班信息
		if (!schedulesToInsert.isEmpty()) {
			workerSkillScheduleMapper.insertBatch(schedulesToInsert);
		}
		return R.ok(true);
	}

	@Override
	public R<List<TagVo>> getSkillTags(List<Long> tagIds) {
		if (CollectionUtils.isEmpty(tagIds)) {
			return R.ok(Collections.emptyList());
		}
		// 1. 构建Redis键列表
		List<String> keys = tagIds.stream()
				.map(id -> RedisKeyEnum.TAG_NAME_KEY_PREFIX.getValue() + id)
				.toList();
		// 2. 使用Pipeline批量获取缓存
		List<Object> cachedNames = stringStringRedisTemplate.executePipelined((RedisCallback<String>) connection -> {
//			StringRedisConnection stringConn = (StringRedisConnection) connection;
//			keys.forEach(stringConn::get);
			keys.forEach(key ->{
				// 使用stringCommands()替代弃用的get(byte[])
				byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
				connection.stringCommands().get(keyBytes);
			});
			return null;
		});
		// 3. 处理缓存结果
		List<TagVo> result = new ArrayList<>();
		Set<Long> missingIds = new LinkedHashSet<>();
		for (int i = 0; i < tagIds.size(); i++) {
			Long id = tagIds.get(i);
			String name = (String) cachedNames.get(i);
			if (StringUtils.isNotBlank(name)) {
				result.add(new TagVo(id, name));
			} else if (name == null) { // 缓存未命中
				missingIds.add(id);
			}
		}
		// 4. 处理未命中缓存的ID
		if (!missingIds.isEmpty()) {
			List<SkillTag> dbTags = skillTagMapper.selectList(
					new LambdaQueryWrapper<SkillTag>()
							.select(SkillTag::getId, SkillTag::getTagName)
							.in(SkillTag::getId, missingIds)
							.eq(SkillTag::getDeleted, 0)
			);
			// 更新Redis并合并结果
			updateRedisCache(dbTags, result);
		}
		return R.ok(result);
	}

	@Override
	public R<List<TagListVo>> getSkillTagsByIdList(List<Long> workerIds) {
		try {
			// 1. 参数校验
			if (CollectionUtils.isEmpty(workerIds)) {
				return R.ok(Collections.emptyList());
			}
			// 2. 查询数据库（无需GROUP BY）
			List<WorkerSkillDetail> records = workerSkillDetailMapper.selectList(
					new LambdaQueryWrapper<WorkerSkillDetail>()
							.select(WorkerSkillDetail::getWorkerId,
									WorkerSkillDetail::getTagId,
									WorkerSkillDetail::getTagName)
							.in(WorkerSkillDetail::getWorkerId, workerIds)
			);
			// 3. 使用HashMap分组（高效）
			Map<Long, List<TagVo>> tagMap = records.stream()
					.collect(Collectors.groupingBy(
							WorkerSkillDetail::getWorkerId,
							HashMap::new,  // 默认HashMap，无顺序但效率高
							Collectors.mapping(
									r -> new TagVo(r.getTagId(), r.getTagName()),
									Collectors.toList()
							)
					));

			// 4. 按原始输入顺序构建结果
			List<TagListVo> result = workerIds.stream()  // 遍历输入的workerIds顺序
					.map(userId -> new TagListVo()
							.setUserId(userId)
							.setTags(tagMap.getOrDefault(userId, Collections.emptyList())))
					.collect(Collectors.toList());
			return R.ok(result);
		} catch (Exception e) {
			log.error("技能标签查询失败，用户列表: {}，异常信息: {}", workerIds, e.getMessage(), e);
			throw new SkillOperateFailException(ApiResponse.TAG_LIST_NOT_FOUND);
		}
	}

	private void updateRedisCache(List<SkillTag> dbTags, List<TagVo> result) {
		// 1. 更新结果集
		dbTags.forEach(tag -> {
			result.add(new TagVo(tag.getId(), tag.getTagName()));
			String key = RedisKeyEnum.TAG_NAME_KEY_PREFIX.getValue() + tag.getId();
			stringStringRedisTemplate.opsForValue().set(key, tag.getTagName(), 30, TimeUnit.MINUTES);
		});

		// 2. 处理不存在的数据（防穿透）
		Set<Long> existIds = dbTags.stream().map(SkillTag::getId).collect(Collectors.toSet());
		stringStringRedisTemplate.executePipelined((RedisCallback<Void>) connection -> {
			StringRedisSerializer keySerializer = new StringRedisSerializer();
			existIds.forEach(id ->{
					// 手动序列化键和值
			byte[] keyBytes = keySerializer.serialize(
					RedisKeyEnum.TAG_NAME_KEY_PREFIX.getValue() + id
			);
			byte[] valueBytes = keySerializer.serialize(""); // 空字符串防穿透

			// 调用stringCommands().set()方法
				if (keyBytes != null) {
					if (valueBytes != null) {
						connection.stringCommands().set(
								keyBytes,
								valueBytes,
								Expiration.seconds(300),
								RedisStringCommands.SetOption.SET_IF_ABSENT
						);
					}
				}
			});
		return null;
		});
	}

	// ==== 分类处理技能 ====
	private SkillClassificationResult classifySkills(
			List<SkillCreateDTO> skills,
			Map<Long, WorkerSkillDetail> existingSkillsMap,
			Long userId
	) {
		List<WorkerSkillDetail> newSkills = new ArrayList<>();
		Map<Long, List<WorkSchedule>> schedulesToProcess = new HashMap<>();
		for (SkillCreateDTO dto : skills) {
			WorkerSkillDetail existingSkill = existingSkillsMap.get(dto.getTagId());
			if (existingSkill != null) {
				// 已有技能：记录需要处理的排班
				schedulesToProcess.put(existingSkill.getId(), dto.getWorkSchedule());
			} else {
				// 新技能：构建实体并收集
				WorkerSkillDetail newSkill = new WorkerSkillDetail();
				newSkill.setWorkerId(userId);
				newSkill.setTagId(dto.getTagId());
//				newSkill.setTagName(dto.getTagName());
//				newSkill.setDescription(dto.getDescription());
				newSkills.add(newSkill);
				// 新技能的排班后续处理
				schedulesToProcess.put(null, dto.getWorkSchedule()); // 用null占位，插入后替换为真实ID
			}
		}
		return new SkillClassificationResult(newSkills, schedulesToProcess);
	}

	// ==== 处理所有排班信息 ====
	private List<WorkerSkillSchedule> processAllSchedules(Map<Long, List<WorkSchedule>> schedulesToProcess) {
		List<WorkerSkillSchedule> schedulesToInsert = new ArrayList<>();
		schedulesToProcess.forEach((skillId, schedules) -> {
			if (skillId == null || CollectionUtils.isEmpty(schedules)) return;
			// 查询该技能下已存在的排班组合
			Set<ScheduleKey> existingScheduleKeys = workerSkillScheduleMapper.selectList(
							new LambdaQueryWrapper<WorkerSkillSchedule>()
									.eq(WorkerSkillSchedule::getSkillId, skillId)
									.select(
											WorkerSkillSchedule::getDayOfWork,
											WorkerSkillSchedule::getWorkStartTime,
											WorkerSkillSchedule::getWorkEndTime
									)
					).stream()
					.map(s -> new ScheduleKey(s.getDayOfWork(), s.getWorkStartTime(), s.getWorkEndTime()))
					.collect(Collectors.toSet());
			// 过滤新排班
			List<WorkerSkillSchedule> validSchedules = schedules.stream()
					.filter(s -> !existingScheduleKeys.contains(
							new ScheduleKey(s.getDayOfWork(), s.getWorkStartTime(), s.getWorkEndTime())
					))
					.map(s -> {
						WorkerSkillSchedule schedule = new WorkerSkillSchedule();
						schedule.setSkillId(skillId);
						schedule.setDayOfWork(s.getDayOfWork());
						schedule.setWorkStartTime(s.getWorkStartTime());
						schedule.setWorkEndTime(s.getWorkEndTime());
						return schedule;
					})
					.toList();
			schedulesToInsert.addAll(validSchedules);
		});
		return schedulesToInsert;
	}
}
