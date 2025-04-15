package com.deeplove.neighborhelp.activityService.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.enums.ActivityStatusEnum;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.activityService.exceptionhandle.ActivityOperateFailException;
import com.deeplove.neighborhelp.activityService.mapper.ActivityMapper;
import com.deeplove.neighborhelp.activityService.service.IActivityUserService;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
import com.deeplove.neighborhelp.activityService.util.ConvertUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.model.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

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
	private final RemoteUserService remoteUserService;
	private final ActivityMapper activityMapper;
	@Override
	public R<Boolean> signUpActivity(Long activityId) {
		ActivityUser activityUser = new ActivityUser();
		long userId = StpUtil.getLoginIdAsLong();
		// 获取用户身份
		LoginUser loginUser = remoteUserService.infoByUserId(userId).getData();
		List<String> roles =  loginUser.getRoles().stream().toList();
		String userRole = ConvertUtils.getCurrentUserRole(roles);
		if(Objects.equals(userRole, UserRoleEnum.VILLAGE.getValue())){
			return R.fail("社区用户不能报名活动");
		}
		//查询活动的状态是否是published
		String status=activityMapper.selectById(activityId).getStatus();
		if (!status.equals(ActivityStatusEnum.PUBLISHED.getValue())) {
			return R.fail("非报名中活动不能进行报名操作");
		}
		// 1. 校验是否已报名
		Long count = baseMapper.selectCount(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		if (count > 0) {
			throw new ActivityOperateFailException(ApiResponse.DUPLICATE_REGISTERATION);
		}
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
	public R<Void> signInByQRCode(Long activityId) {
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
		return R.ok();
	}

	@Override
	public R<Void> commentActivity(Long activityId, String comment) {
		long userId = StpUtil.getLoginIdAsLong();
		// 1. 查询用户活动记录
		ActivityUser record = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		// 2. 校验记录是否存在
		if (record == null) {
			throw new ActivityOperateFailException(ApiResponse.NO_REGISTERATION);
		}
		boolean success = update(Wrappers.<ActivityUser>lambdaUpdate()
				.eq(ActivityUser::getId, record.getId())
				.set(ActivityUser::getComment, comment)
				.set(ActivityUser::getUpdateTime, LocalDateTime.now()));
		if (!success) {
			throw new ActivityOperateFailException(ApiResponse.COMMENT_FAILED);
		}
		return R.ok();
	}

	@Override
	public R<Void> submitSuggestion(Long activityId, String suggestion) {
		long userId = StpUtil.getLoginIdAsLong();
		//1查询是否已提交过建议
		ActivityUser activityUser = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		if (activityUser != null && activityUser.getSuggestion() != null) {
			throw new ActivityOperateFailException(ApiResponse.DUPLICATE_SUGGESTION);
		}
		boolean success = update(Wrappers.<ActivityUser>lambdaUpdate()
				.set(ActivityUser::getSuggestion, suggestion)
				.set(ActivityUser::getUpdateTime, LocalDateTime.now())
				.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserId, userId));
		if (!success) {
			throw new ActivityOperateFailException(ApiResponse.SUGGEST_FAILED);
		}
		return R.ok();
	}
}
