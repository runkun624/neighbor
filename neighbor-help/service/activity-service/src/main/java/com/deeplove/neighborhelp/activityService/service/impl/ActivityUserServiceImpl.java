package com.deeplove.neighborhelp.activityService.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.enums.SuggestionResultEnum;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.enums.UserRegistration;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.activityService.exceptionhandle.ActivityOperateFailException;
//import com.deeplove.neighborhelp.activityService.interfaces.feignClient.UserFeignService;
import com.deeplove.neighborhelp.activityService.service.IActivityUserService;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
//import com.deeplove.neighborhelp.activityService.service.UserContextService;
import com.deeplove.neighborhelp.activityService.util.ConvertUtils;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.ruoyi.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author 邹璞
 * @className ActivityUserServiceImpl
 * @description 用户活动接口  服务实现类
 * @date 2025/3/26 上午12:43
 * @Version 1.0
 */
@Service
@RequiredArgsConstructor
public class ActivityUserServiceImpl extends ServiceImpl<ActivityUserMapper, ActivityUser> implements IActivityUserService {
	@Autowired
	private UserContextServiceImpl userContextService;
	//private  final UserFeignService sysUserClient;

	@Override
	public R<Boolean> signUpActivity(Long activityId) {
		ActivityUser activityUser = new ActivityUser();
		long userId = StpUtil.getLoginIdAsLong();
		// 1. 校验是否已报名
		Long count = baseMapper.selectCount(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		if (count > 0) {
			throw new ActivityOperateFailException(ApiResponse.REGISTER_ACTIVITY_FAILED);
		}
		// 获取用户身份
		//String userRole = userContextService.getCurrentUserRole(userId);
		/*R<User> response = sysUserClient.getUserSelfProfile();
		List<String> roles = response.getData().getRoleKeys();
		String userRole = ConvertUtils.getCurrentUserRole(roles);*/
		String userRole ="user";
		activityUser.setRoleName(userRole);
		// 3. 创建报名记录
		activityUser.setActivityId(activityId);
		activityUser.setUserId(userId);
		activityUser.setUserStatus(UserPartStatus.REGISTERED.getValue());
		activityUser.setCreateTime(LocalDateTime.now());
		activityUser.setUpdateTime(LocalDateTime.now());
		// 4. 插入数据库
		boolean success = baseMapper.insert(activityUser) > 0;
		if (!success) {
			throw new ActivityOperateFailException(ApiResponse.REGISTER_ACTIVITY_FAILED);
		}
		return R.ok(true);
	}

	@Override
	public R<Boolean> cancelRegistrationForActivity(Long activityId) {
		long userId = StpUtil.getLoginIdAsLong();
		// 1. 检查是否存在报名记录
		ActivityUser record = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		if (record == null) {
			throw new ActivityOperateFailException(ApiResponse.NO_REGISTERATION);
		}
		// 2. 执行删除操作
		int deleteCount = baseMapper.delete(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		// 3. 返回操作结果
		boolean success = deleteCount > 0;
		if (!success) {
			throw new ActivityOperateFailException(ApiResponse.REGISTER_ACTIVITY_FAILED);
		}
		return R.ok(true);
	}

	@Override
	public R<UserRegistration> signInByQRCode(Long activityId) {
		long userId = StpUtil.getLoginIdAsLong();
		// 1. 查询用户活动记录
		ActivityUser record = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		// 2. 状态校验
		if (record == null) {
			throw new ActivityOperateFailException(ApiResponse.NO_REGISTERATION);
		}
		if (UserPartStatus.CHECKED_IN.getValue().equals(record.getUserStatus())) {
			throw new ActivityOperateFailException(ApiResponse.DUPLICATE_CKECK);
		}
		// 3. 更新签到状态
		boolean success = update(Wrappers.<ActivityUser>lambdaUpdate()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId)
				.set(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN.getValue())
				.set(ActivityUser::getUpdateTime, LocalDateTime.now()));

		if (!success) {
			throw new ActivityOperateFailException(ApiResponse.CKECK_FAILED);
		}
		return R.ok(UserRegistration.CHECK_SUCCESS);
	}

	@Override
	public boolean commentActivity(Long activityId, String comment) {
		long userId = StpUtil.getLoginIdAsLong();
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
		long userId = StpUtil.getLoginIdAsLong();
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
