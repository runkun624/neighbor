package com.deeplove.neighborhelp.activityService.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.domain.dto.AuthRequestDto;
import com.deeplove.neighborhelp.activityService.domain.po.Activity;
import com.deeplove.neighborhelp.activityService.domain.po.Authentication;
import com.deeplove.neighborhelp.activityService.domain.vo.UserActivityVo;
import com.deeplove.neighborhelp.activityService.enums.ActivityStatusEnum;
import com.deeplove.neighborhelp.activityService.enums.AuthTypeEnum;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.activityService.mapper.ActivityMapper;
import com.deeplove.neighborhelp.activityService.service.IActivityUserService;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
import com.deeplove.neighborhelp.activityService.service.IAuthenticationService;
import com.deeplove.neighborhelp.activityService.util.ConvertUtils;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.dto.AddRoleDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.model.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author 邹璞
 * @className ActivityUserServiceImpl
 * @description 用户活动接口  服务实现类
 * @date 2025/3/26 上午12:43
 * @Version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityUserServiceImpl extends ServiceImpl<ActivityUserMapper, ActivityUser> implements IActivityUserService {
    private final RemoteUserService remoteUserService;
    private final ActivityMapper activityMapper;
    private final IUserClient userFeignService;
    private final IAuthenticationService authenticationService;

    @Override
    public R<UserActivityVo> signUpActivity(Long activityId) {
        ActivityUser activityUser = new ActivityUser();
        long userId = StpUtil.getLoginIdAsLong();
        R<LoginUser> response = remoteUserService.infoByUserId(userId);
        LoginUser loginUser = response.getData();
        List<String> roles = loginUser.getRoles().stream().toList();
        String userRole = ConvertUtils.getCurrentUserRole(roles);
        if (Objects.equals(userRole, UserRoleEnum.VILLAGE.getValue())) {
            return R.fail("社区用户不能报名活动");
        }
        //查询活动的状态是否是published
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            return R.fail("活动不存在");
        }
        String status = activity.getStatus();
        if (!status.equals(ActivityStatusEnum.PUBLISHED.getValue())) {
            return R.fail("非报名中活动不能进行报名操作");
        }
        // 1. 校验是否已报名
        Long count = baseMapper.selectCount(Wrappers.<ActivityUser>lambdaQuery()
                .eq(ActivityUser::getActivityId, activityId)
                .eq(ActivityUser::getUserId, userId));
        if (count > 0) {
            return R.fail(ApiResponse.DUPLICATE_REGISTERATION.getCode(), ApiResponse.DUPLICATE_REGISTERATION.getMsg());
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
            return R.fail(ApiResponse.REGISTER_ACTIVITY_FAILED.getCode(), ApiResponse.REGISTER_ACTIVITY_FAILED.getMsg());
        }
        UserActivityVo userActivityVo = new UserActivityVo();
        userActivityVo.setSigned(true);
        return R.ok(userActivityVo);
    }

    @Override
    public R<Boolean> cancelRegistrationForActivity(Long activityId) {
        long userId = StpUtil.getLoginIdAsLong();
        // 1. 检查是否存在报名记录
        ActivityUser record = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
                .eq(ActivityUser::getActivityId, activityId)
                .eq(ActivityUser::getUserId, userId));
        if (record == null) {
            return R.fail(ApiResponse.NO_REGISTERATION.getCode(), ApiResponse.NO_REGISTERATION.getMsg());
        }
        // 2. 执行删除操作
        int deleteCount = baseMapper.delete(Wrappers.<ActivityUser>lambdaQuery()
                .eq(ActivityUser::getActivityId, activityId)
                .eq(ActivityUser::getUserId, userId));
        // 3. 返回操作结果
        boolean success = deleteCount > 0;
        if (!success) {
            return R.fail(ApiResponse.REGISTER_ACTIVITY_FAILED.getCode(), ApiResponse.REGISTER_ACTIVITY_FAILED.getMsg());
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
            return R.fail(ApiResponse.NO_REGISTERATION.getCode(), ApiResponse.NO_REGISTERATION.getMsg());
        }
        if (UserPartStatus.CHECKED_IN.getValue().equals(record.getUserStatus())) {
            return R.fail(ApiResponse.DUPLICATE_CKECK.getCode(), ApiResponse.DUPLICATE_CKECK.getMsg());
        }
        // 3. 更新签到状态
        boolean success = update(Wrappers.<ActivityUser>lambdaUpdate()
                .eq(ActivityUser::getActivityId, activityId)
                .eq(ActivityUser::getUserId, userId)
                .set(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN.getValue())
                .set(ActivityUser::getCheckinTime, LocalDateTime.now()));

        if (!success) {
            return R.fail(ApiResponse.CKECK_FAILED.getCode(), ApiResponse.CKECK_FAILED.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<Void> commentActivity(Long activityId, String comment) {
        long userId = StpUtil.getLoginIdAsLong();
        // 1. 查询用户活动记录
        ActivityUser record = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
                .eq(ActivityUser::getActivityId, activityId)
                .eq(ActivityUser::getUserId, userId)
                .eq(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN.getValue()));
        // 2. 校验记录是否存在
        if (record == null) {
            return R.fail(ApiResponse.NO_REGISTERATION.getCode(), ApiResponse.NO_REGISTERATION.getMsg());
        }
        // 新增活动状态校验（需根据实际枚举值调整）
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            return R.fail("活动不存在");
        }
        String activityStatus = activity.getStatus();
        if (!ActivityStatusEnum.ENDED.getValue().equals(activityStatus)) {
            return R.fail(ApiResponse.ACTIVITY_STATUS_INCORRECT.getCode(), ApiResponse.ACTIVITY_STATUS_INCORRECT.getMsg());
        }
        boolean success = update(Wrappers.<ActivityUser>lambdaUpdate()
                .eq(ActivityUser::getId, record.getId())
                .set(ActivityUser::getComment, comment)
                .set(ActivityUser::getUpdateTime, LocalDateTime.now()));
        if (!success) {
            return R.fail(ApiResponse.COMMENT_FAILED.getCode(), ApiResponse.COMMENT_FAILED.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<Void> submitSuggestion(Long activityId, String suggestion) {
        long userId = StpUtil.getLoginIdAsLong();
        //1查询是否已提交过建议
        ActivityUser activityUser = baseMapper.selectOne(Wrappers.<ActivityUser>lambdaQuery()
                .eq(ActivityUser::getActivityId, activityId)
                .eq(ActivityUser::getUserId, userId)
                .eq(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN.getValue()));
        if (activityUser == null) {
            return R.fail(ApiResponse.NO_REGISTERATION.getCode(), ApiResponse.NO_REGISTERATION.getMsg());
        }
        if (activityUser.getSuggestion() != null) {
            return R.fail(ApiResponse.DUPLICATE_SUGGESTION.getCode(), ApiResponse.DUPLICATE_SUGGESTION.getMsg());
        }
        // 新增活动状态校验（需根据实际枚举值调整）
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            return R.fail("活动不存在");
        }
        String activityStatus = activity.getStatus();
        if (!ActivityStatusEnum.ENDED.getValue().equals(activityStatus)) { // 假设 ENDED 是结束状态
            return R.fail(ApiResponse.ACTIVITY_STATUS_INCORRECT.getCode(), ApiResponse.ACTIVITY_STATUS_INCORRECT.getMsg());
        }
        boolean success = update(Wrappers.<ActivityUser>lambdaUpdate()
                .set(ActivityUser::getSuggestion, suggestion)
                .set(ActivityUser::getUpdateTime, LocalDateTime.now())
                .eq(ActivityUser::getActivityId, activityId)
                .eq(ActivityUser::getUserId, userId));
        if (!success) {
            return R.fail(ApiResponse.SUGGEST_FAILED.getCode(), ApiResponse.SUGGEST_FAILED.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<Void> submitAuthentication(AuthRequestDto request) {
        // 1. 鉴权并获取用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 判断参数是否完整
        if (request == null ||
                request.getAuthType() == null ||
                request.getUserRealName() == null ||
                request.getPhone() == null ||
                request.getAddress() == null ||
                request.getEmail() == null ||
                request.getOrgName() == null) {
            throw new IllegalArgumentException("参数不完整");
        }
        UserInfoByIdVo resultData = null;
        R<List<UserInfoByIdVo>> result = userFeignService.getUserListByIds(Collections.singletonList(userId));
        if (result != null && Objects.equals(result.getCode(), "200") && !CollectionUtils.isEmpty(result.getData())) {
            resultData = result.getData().get(0);
        } else {
            return R.fail("运营者用户不存在");
        }
        //验证认证信息是否正确
        if (resultData == null || !Objects.equals(resultData.getRealName(), request.getUserRealName()) || !Objects.equals(resultData.getPhoneNumber(), request.getPhone())) {
            return R.fail("认证信息错误");
        }
        //调用用户接口，插入身份表
        AddRoleDto addRoleDto = getAddRoleDto(request, userId);
        if (!Objects.equals(userFeignService.addUserRole(addRoleDto).getCode(), "200")) {
            return R.fail("身份认证失败");
        }
        //认证成功，插入认证表
        Authentication authentication = new Authentication()
                .setUserId(userId)
                .setCertificationType(request.getAuthType())
                .setPhone(request.getPhone())
                .setAddress(request.getAddress())
                .setEmail(request.getEmail())
                .setCertificationTitle(request.getOrgName());
        boolean success = authenticationService.save(authentication);
        if (!success) {
            return R.fail("身份认证失败");
        }
        return R.ok();
    }

    private static AddRoleDto getAddRoleDto(AuthRequestDto request, Long userId) {
        AddRoleDto addRoleDto = new AddRoleDto();
        if (Objects.equals(request.getAuthType(), AuthTypeEnum.SOCIAL_ORGANIZATION.getAuthType())) {
            //社会组织认证、社区
            addRoleDto.setUserId(userId); // 从认证结果获取用户ID
            addRoleDto.setRoleKey(UserRoleEnum.VILLAGE.getValue()); // 角色标识需与用户服务约定
        } else if (Objects.equals(request.getAuthType(), AuthTypeEnum.LOVE_ORGANIZATION.getAuthType())) {
            //爱心组织认证、企业
            addRoleDto.setUserId(userId);
            addRoleDto.setRoleKey(UserRoleEnum.ORGANIZATION.getValue());
        }
        return addRoleDto;
    }
}
