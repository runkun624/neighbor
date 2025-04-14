package com.deeplove.neighborhelp.skillService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.skillService.domain.dto.CreateSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.DeleteSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.enums.RedisKeyEnum;
import com.deeplove.neighborhelp.skillService.exceptionhandle.SkillOperateFailException;
import com.deeplove.neighborhelp.skillService.mapper.SkillTagMapper;
import com.deeplove.neighborhelp.skillService.service.ITagService;
import com.ruoyi.common.core.domain.R;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import javax.sql.DataSource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author 邹璞
 * @className TagServiceImpl
 * @description
 * @date 2025/4/5 上午10:35
 * @Version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TagServiceImpl extends ServiceImpl<SkillTagMapper, SkillTag> implements ITagService {
	private final RedisTemplate<String, Object> redisTemplate;
	private final DataSource dataSource;
	private final SkillTagMapper skillTagMapper;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Void> createSkillTag(CreateSkillTagDTO request) {
		try {
			// 1. DTO转Tag实体列表
			List<SkillTag> tagList = request.getList().stream()
					.map(item -> {
						SkillTag tag = new SkillTag();
						tag.setTagName(item.getTagName());
						tag.setDeleted(0);
						return tag;
					})
					.collect(Collectors.toList());

			// 2. 批量插入skill_tag表
			if (!tagList.isEmpty()) {
				this.saveBatch(tagList); // 使用自定义批量插入方法或saveBatch
			}
			// 3. 更新Redis
			List<Long> tagIds = tagList.stream()
					.map(SkillTag::getId)
					.toList();
			// 添加到tag_list:ids集合
			if (!tagIds.isEmpty()) {
				TransactionSynchronizationManager.registerSynchronization(
						new TransactionSynchronization() {
							@Override
							public void afterCommit() {
								// Redis操作移到这里
								redisTemplate.opsForSet().add(RedisKeyEnum.TAG_LIST_KEY.getValue(), tagIds.toArray());
								// 批量设置tag_name缓存
								tagList.forEach(tag -> redisTemplate.opsForValue().set(
										RedisKeyEnum.TAG_NAME_KEY_PREFIX.getValue() + tag.getId(),
										tag.getTagName()
								));
							}
						});
			}
			return R.ok(null);
		} catch (Exception e) {
			// 事务自动回滚
			throw new SkillOperateFailException(ApiResponse.CREATE_TAG_FAILED);
		} /*finally {
			((HikariDataSource) dataSource).evictConnection(
					TransactionSynchronizationManager.getResource(dataSource)
			);
		}*/
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Void> deleteSkillTags(DeleteSkillTagDTO request) {
		List<Long> tagIds = request.getList();
		if (CollectionUtils.isEmpty(tagIds)) {
			throw new SkillOperateFailException(ApiResponse.DELETE_TAG_FAILED);
		}
		try {
			// 1. 逻辑删除数据库记录（需配置MyBatis Plus逻辑删除）
			LambdaUpdateWrapper<SkillTag> updateWrapper = new LambdaUpdateWrapper<>();
			updateWrapper.in(SkillTag::getId, tagIds)       // 通过方法引用指定字段
					.set(SkillTag::getDeleted, 1);    // 逻辑删除字段
			this.update(updateWrapper);
			// 2. 更新Redis（需保证原子性）
			// 从集合中移除tagIds
			redisTemplate.opsForSet().remove(RedisKeyEnum.TAG_LIST_KEY.getValue(), tagIds.toArray());
			// 批量删除tag_name缓存
			List<String> keysToDelete = tagIds.stream()
					.map(id -> RedisKeyEnum.TAG_NAME_KEY_PREFIX.getValue() + id)
					.collect(Collectors.toList());
			redisTemplate.delete(keysToDelete);
			return R.ok(null);
		} catch (Exception e) {
			log.error("删除技能标签失败: {}", e.getMessage(), e);
			throw new SkillOperateFailException(ApiResponse.DELETE_TAG_FAILED);
		}
	}

	@Override
	public Map<Long, String> getTagNamesByIds(List<Long> tagIds) {
		if (CollectionUtils.isEmpty(tagIds)) {
			return Collections.emptyMap();
		}
		// 使用 LambdaQueryWrapper 构建查询条件
		List<SkillTag> tags = skillTagMapper.selectList(
				new LambdaQueryWrapper<SkillTag>()
						.select(SkillTag::getId, SkillTag::getTagName) // 明确指定查询字段
						.eq(SkillTag::getDeleted, 0)                  // WHERE deleted = 0
						.in(SkillTag::getId, tagIds)                // WHERE id IN (tagIds)
		);

		return tags.stream()
				.collect(Collectors.toMap(
						SkillTag::getId,
						SkillTag::getTagName,
						(oldVal, newVal) -> oldVal // 重复键处理（按需选择策略）
				));
	}

}
