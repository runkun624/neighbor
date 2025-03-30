package com.deeplove.neighborhelp.activityService.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.activityService.enums.SuggestionResultEnum;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.enums.UserRegistration;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.activityService.service.IActivityUserService;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * @author 邹璞
 * @className ActivityUserServiceImpl
 * @description 用户活动接口  服务实现类
 * @date 2025/3/26 上午12:43
 * @Version 1.0
 */
@Service
public class ActivityUserServiceImpl extends ServiceImpl<ActivityUserMapper, ActivityUser> implements IActivityUserService {
	@Override
	public boolean signUpActivity(Long activityId) {
		ActivityUser activityUser = new ActivityUser();
		// 获取用户id，调用stpUtils工具类,
		// long userId = (long) StpUtil.getLoginId();
		//TODO 暂定3
		long userId = 3;
		// 1. 校验是否已报名
		Long count = baseMapper.selectCount(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		if (count > 0) {
			//返回操作失败
			return false;
		}
		// 获取用户身份，查询...表
		//TODO 获取用户身份，查询...表，暂定为自定义
		String userRole = UserRoleEnum.USER.getValue();
		Long roleId = 1L;
		activityUser.setRoleId(roleId);
		activityUser.setRoleName(userRole);
		// 3. 创建报名记录
		activityUser.setActivityId(activityId);
		activityUser.setUserId(userId);
		activityUser.setUserStatus(UserPartStatus.REGISTERED.getValue());
		activityUser.setCreateTime(LocalDateTime.now());
		activityUser.setUpdateTime(LocalDateTime.now());
		// 4. 插入数据库
		return baseMapper.insert(activityUser) > 0;
	}

	@Override
	public boolean cancelRegistrationForActivity(Long activityId) {
		// 获取用户ID（待替换为真实获取逻辑）
		//TODO 获取用户ID，调用stpUtils工具类,
		//long userId = (long) StpUtil.getLoginId();
		long userId = 3L; // 暂时固定值，后续需替换为 StpUtil.getLoginId()
		// 1. 检查是否存在报名记录
		ActivityUser record = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		if (record == null) {
			return false; // 未找到报名记录
		}
		// 2. 执行删除操作
		int deleteCount = baseMapper.delete(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		// 3. 返回操作结果
		return deleteCount > 0;
	}

	@Override
	public UserRegistration signInByQRCode(Long activityId) {
		// 获取用户ID（待替换为真实获取逻辑）
		long userId = 3L;
		// TODO 替换为 StpUtil.getLoginId()

		//long userId = (long) StpUtil.getLoginId();
		// 1. 查询用户活动记录
		ActivityUser record = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		// 2. 状态校验
		if (record == null) {
			return UserRegistration.NO_REGISTRATION; // 未报名错误码
		}
		if (UserPartStatus.CHECKED_IN.getValue().equals(record.getUserStatus())) {
			return UserRegistration.DUPLICATE_CHECK; // 重复签到错误码
		}
		// 3. 更新签到状态
		boolean success = update(Wrappers.<ActivityUser>lambdaUpdate()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId)
				.set(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN.getValue())
				.set(ActivityUser::getUpdateTime, LocalDateTime.now()));

		return success ? UserRegistration.CHECK_SUCCESS : UserRegistration.CHECK_FAILED; // 返回操作结果
	}

	@Override
	public boolean commentActivity(Long activityId, String comment) {
		// 获取用户ID（TODO: 替换为真实获取逻辑）
		//Long userId = StpUtil.getLoginIdAsLong();
		long userId = 3L;
		// 1. 查询用户活动记录
		ActivityUser record = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		// 2. 校验记录是否存在
		if (record == null) {
			return false;
		}
		// 4. 更新评价内容
		return update(Wrappers.<ActivityUser>lambdaUpdate()
				.eq(ActivityUser::getId, record.getId())
				.set(ActivityUser::getComment, comment)
				.set(ActivityUser::getUpdateTime, LocalDateTime.now()));
	}

	@Override
	public SuggestionResultEnum submitSuggestion(Long activityId, String suggestion) {
		// 获取当前用户（示例伪代码）
		//TODO 获取当前用户，调用stpUtils工具类,
		//Long userId = StpUtil.getLoginIdAsLong();
		Long userId = 3L;
		//1查询是否已提交过建议
		ActivityUser activityUser = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		if (activityUser != null && activityUser.getSuggestion() != null) {
			return SuggestionResultEnum.DUPLICATE_SUGGESTION;
		}
		boolean success = update(Wrappers.<ActivityUser>lambdaUpdate()
				.set(ActivityUser::getSuggestion, suggestion)
				.set(ActivityUser::getUpdateTime, LocalDateTime.now())
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		return success ? SuggestionResultEnum.SUGGEST_SUCCESS : SuggestionResultEnum.SUGGEST_FAILED;
	}
}
