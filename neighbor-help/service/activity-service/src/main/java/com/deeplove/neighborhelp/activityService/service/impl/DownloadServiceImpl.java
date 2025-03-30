package com.deeplove.neighborhelp.activityService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.domain.vo.SuggestionVo;
import com.deeplove.neighborhelp.activityService.domain.vo.UserStatusForActivityVo;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
import com.deeplove.neighborhelp.activityService.service.IDownloadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author 邹璞
 * @className DownloadServiceImpl
 * @description
 * @date 2025/3/28 上午1:21
 * @Version 1.0
 */
@Service
public class DownloadServiceImpl extends ServiceImpl<ActivityUserMapper, ActivityUser> implements IDownloadService {
	@Autowired
	private ActivityUserMapper activityUserMapper;

	@Override
	public byte[] generateExcelFile(Long activityId, String type) {
		// 根据类型获取数据
		List<?> dataList = switch (type) {
			case "suggestion" -> fetchSuggestionData(activityId);
			case "sigApplicants" -> fetchSigData(activityId, "Applicants");
			case "sigWorkers" -> fetchSigData(activityId, "Workers");
			case "sigEnterprises" -> fetchSigData(activityId, "Enterprises");
			case "attApplicants" -> fetchAttData(activityId, "Applicants");
			case "attWorkers" -> fetchAttData(activityId, "Workers");
			case "attEnterprises" -> fetchAttData(activityId, "Enterprises");
			case "total" -> fetchTotalData(activityId);
			default -> throw new IllegalArgumentException("无效的下载类型: " + type);
		};
		if (dataList != null) {
			//TODO 生成excel文件

		}

		return null;
	}

	private List<?> fetchTotalData(Long activityId) {
		//获取所有报名用户的信息
        // 1. 从 activity-user 表查询基础数据（userid 和 user_status）
		List<ActivityUser> activityUsers = activityUserMapper.selectList(
				new LambdaQueryWrapper<ActivityUser>()
						.eq(ActivityUser::getActivityId, activityId)
						.select(
								ActivityUser::getUserId,
								ActivityUser::getUserStatus
						)
		);
		// 2. 提取所有 userid（用于查询用户名）
		Set<Long> userIds = activityUsers.stream()
				.map(ActivityUser::getUserId)
				.collect(Collectors.toSet());

		// 3. 批量获取用户名（假设已实现 getUserRealnameMap 方法）
		Map<Long, String> userRealnameMap = getUserRealnameMap(userIds);
        // 4. 转换数据为 UserStatusForActivityVo 列表
		return activityUsers.stream()
				.map(entity -> {
					UserStatusForActivityVo vo = new UserStatusForActivityVo();
					vo.setUserId(entity.getUserId());
					// 设置用户名（处理用户不存在的情况）
					if (userRealnameMap != null) {
						vo.setUserName(
								userRealnameMap.getOrDefault(entity.getUserId(), "未知用户")
						);
						// 根据 user_status 转换状态描述
						vo.setUserStatus(
								convertUserStatus(entity.getUserStatus())
						);
						return vo;
					}
					return null;
				})
				.collect(Collectors.toList());
	}

	private List<?> fetchAttData(Long activityId, String type) {
		//根据type值查询
		//TODO 需要查询到参与用户的id，然后调用其他模块接口判断id的身份，最后得到id和name
		//1. 从 activity-user 表查询基础数据（userid 和 user_status）
//		List<ActivityUser> activityUsers = activityUserMapper.selectList(
//				new LambdaQueryWrapper<ActivityUser>()
//						.eq(ActivityUser::getActivityId, activityId)
//						.eq(ActivityUser::, type)
//						.select(
//								ActivityUser::getUserId,
//								ActivityUser::getUserStatus
//						)
//		);
		List<ActivityUser> activityUsers = List.of();
		// 2. 提取所有 userid（用于查询用户名）
		Set<Long> userIds = activityUsers.stream()
				.map(ActivityUser::getUserId)
				.collect(Collectors.toSet());

		// 3. 批量获取用户名（假设已实现 getUserRealnameMap 方法）
		Map<Long, String> userRealnameMap = getUserRealnameMap(userIds);
// 4. 转换数据为 UserStatusForActivityVo 列表
		return activityUsers.stream()
				.map(entity -> {
					UserStatusForActivityVo vo = new UserStatusForActivityVo();
					vo.setUserId(entity.getUserId());
					// 设置用户名（处理用户不存在的情况）
					if (userRealnameMap != null) {
						vo.setUserName(
								userRealnameMap.getOrDefault(entity.getUserId(), "未知用户")
						);
						// 根据 user_status 转换状态描述
						vo.setUserStatus(
								convertUserStatus(entity.getUserStatus())
						);
						return vo;
					}
					return null;
				})
				.collect(Collectors.toList());
	}

	private List<?> fetchSigData(Long activityId, String type) {
		//根据type值查询
		//TODO 需要查询到参与用户的id，然后调用其他模块接口判断id的身份，最后得到id和name
		//1. 从 activity-user 表查询基础数据（userid 和 user_status）
//		List<ActivityUser> activityUsers = activityUserMapper.selectList(
//				new LambdaQueryWrapper<ActivityUser>()
//						.eq(ActivityUser::getActivityId, activityId)
//						.eq(ActivityUser::, type)
//						.select(
//								ActivityUser::getUserId,
//								ActivityUser::getUserStatus
//						)
//		);
		List<ActivityUser> activityUsers = List.of();
		// 2. 提取所有 userid（用于查询用户名）
		Set<Long> userIds = activityUsers.stream()
				.map(ActivityUser::getUserId)
				.collect(Collectors.toSet());

		// 3. 批量获取用户名（假设已实现 getUserRealnameMap 方法）
		Map<Long, String> userRealnameMap = getUserRealnameMap(userIds);
        // 4. 转换数据为 UserStatusForActivityVo 列表
		return activityUsers.stream()
				.map(entity -> {
					UserStatusForActivityVo vo = new UserStatusForActivityVo();
					vo.setUserId(entity.getUserId());
					// 设置用户名（处理用户不存在的情况）
					if (userRealnameMap != null) {
						vo.setUserName(
								userRealnameMap.getOrDefault(entity.getUserId(), "未知用户")
						);
						// 根据 user_status 转换状态描述
						vo.setUserStatus(
								convertUserStatus(entity.getUserStatus())
						);
						return vo;
					}
					return null;
				})
				.collect(Collectors.toList());
	}

	//使用LambdaQueryWrapper的查询示例
	private List<SuggestionVo> fetchSuggestionData(Long activityId) {
		// 1. 从 activity-user 表查询原始数据（含 userid）
		List<ActivityUser> activityUsers = activityUserMapper.selectList(
				new LambdaQueryWrapper<ActivityUser>()
						.eq(ActivityUser::getActivityId, activityId)
						.select(
								ActivityUser::getUserId,  // 确保查询包含 userid
								ActivityUser::getSuggestion,
								ActivityUser::getCreateTime
						)
		);
		// 2. 提取所有 userid 并去重
		Set<Long> userIds = activityUsers.stream()
				.map(ActivityUser::getUserId)
				.collect(Collectors.toSet());
		// 3. 批量查询 sys-user 表获取 realname（假设通过 MyBatis 或 Feign 调用）
		Map<Long, String> userRealnameMap = getUserRealnameMap(userIds);
		// 4. 合并数据，构造 SuggestionVO 列表
		return activityUsers.stream()
				.map(entity -> {
							if (userRealnameMap != null) {
								return new SuggestionVo(
										userRealnameMap.getOrDefault(entity.getUserId(), "未知用户"), // 处理用户不存在的情况
										entity.getSuggestion()
										, entity.getCreateTime()
								);
							}
							return null;
						}
				)
				.collect(Collectors.toList());
	}

	private Map<Long, String> getUserRealnameMap(Set<Long> userIds) {
		if (userIds.isEmpty()) {
			return Collections.emptyMap();
		}
		//TODO user-service模块或ruoyi-api-system模块没有提供批量查询用户名的接口
		//方式 1：直接跨库查询（需配置多数据源）
//		List<SysUser> sysUsers = sysUserMapper.selectBatchIds(userIds);
//		// 方式 2：通过 Feign 调用用户服务（微服务场景）
//		// List<SysUser> sysUsers = userServiceClient.listUsersByIds(userIds);
//
//		return sysUsers.stream()
//				.collect(Collectors.toMap(
//						SysUser::getUserId,
//						SysUser::getRealname,
//						(oldValue, newValue) -> oldValue) // 重复时保留旧值
//				);
		return null;
	}

	private String convertUserStatus(String userStatus) {
		if (userStatus == null) return "未知状态";

		// 假设 user_status 的可能值为 "registered"（已报名）和 "checked_in"（已签到）
		// 根据传入的参数动态匹配（或直接定义常量）
		if(UserPartStatus.REGISTERED.getValue().equals(userStatus)){
			return "已报名";
		}else if(UserPartStatus.CHECKED_IN.getValue().equals(userStatus)){
			return "已签到";
		}else{
			return "未知状态";
		}
	}
}

