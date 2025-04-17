package com.deeplove.neighborhelp.activityService.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.domain.dto.ActivityDto;
import com.deeplove.neighborhelp.activityService.domain.dto.ReportDto;
import com.deeplove.neighborhelp.activityService.domain.po.Activity;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityReportItem;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.domain.po.Street;
import com.deeplove.neighborhelp.activityService.domain.query.ActivityBrief;
import com.deeplove.neighborhelp.activityService.domain.query.CommentItem;
import com.deeplove.neighborhelp.activityService.domain.query.CommentStats;
import com.deeplove.neighborhelp.activityService.domain.query.PageResult;
import com.deeplove.neighborhelp.activityService.domain.query.PositiveRatingResult;
import com.deeplove.neighborhelp.activityService.domain.query.ReportItem;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityDetailVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityReportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.CommentVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ReportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.VillageLocationVo;
import com.deeplove.neighborhelp.activityService.enums.ActivityStatusEnum;
import com.deeplove.neighborhelp.activityService.enums.ReportTypeEnum;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.activityService.mapper.*;
import com.deeplove.neighborhelp.activityService.service.IActivityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.activityService.util.ConvertUtils;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.deeplove.neighborhelp.fileService.utils.FileUploadHelper;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;


/**
 * @author 邹璞
 * @className ActivityServiceImpl
 * @description 活动管理的公共接口以及社区特有接口  服务实现类
 * @date 2025/3/26 上午12:38
 * @Version 1.0
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {
    private final ActivityReportMapper activityReportMapper;
    private final ActivityUserMapper activityUserMapper;
    private final ActivityMapper activityMapper;
    private final IFileClient fileFeignService;
    private final IUserClient userFeignService;
    private final RemoteUserService remoteUserService;
    private final VillageMapper villageMapper;
    private final StreetMapper streetMapper;

    @Override
    public R<ActivityDetailVo> getActivityDetail(Long activityId) throws InterruptedException {
        ActivityDetailVo activityDetailVo = new ActivityDetailVo();
        long userId = StpUtil.getLoginIdAsLong();
        LoginUser loginUser = remoteUserService.infoByUserId(userId).getData();
        List<String> roles = loginUser.getRoles().stream().toList();
        String userRole = ConvertUtils.getCurrentUserRole(roles);
        activityDetailVo.setUserRole(userRole);
        // 查询活动基本信息，查activity表，调用activityMapper方法
        Activity activity = baseMapper.selectById(activityId);
        //将activity 赋值给activityDetailVo（无已报名字段）
        BeanUtils.copyProperties(activity, activityDetailVo);
        //R<User> userResult = userFeignService.getUserSelfProfile();
        //获取活动发布者的id，并根据id获取活动发布者的手机号，并根据图片名得到图片url地址
        long createUserId = activity.getCreatedUserid();
        R<LoginUser> userResult = remoteUserService.infoByUserId(createUserId);
        if (userResult == null || !Objects.equals(userResult.getCode(), "200") || userResult.getData() == null) {
            log.error("查看活动详情时，调用ruoyi用户模块失败");
            return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
        }
        SysUser user = userResult.getData().getSysUser();
        String phone = user.getPhonenumber();
        if (StringUtils.isBlank(phone)) {
            log.error("查看活动详情时，调用ruoyi用户模块取的数据中手机号为空");
            return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
        }
        //根据图片名，调用文件服务查询图片url
        activityDetailVo.setPicture(fileFeignService.getPhotoUrl(activity.getPicture(), phone).getData());
        //处理时间复制问题
        activityDetailVo.setStartTime(activity.getStartTime().toString());
        //不处于已结束状态的活动其endtime字段为null，转换为空字符串
        activityDetailVo.setEndTime(ConvertUtils.safeToString(activity.getEndTime()));
        //获取已报名人数字段
        activityDetailVo.setRegisterAmount(activityUserMapper.selectCount(
                Wrappers.<ActivityUser>lambdaQuery()
                        .eq(ActivityUser::getActivityId, activityId)
        ));
        //查询用户参与状态，查activity_report_item表，调用activityReportMapper方法
        ActivityUser activityUser = activityUserMapper.selectOne(
                Wrappers.<ActivityUser>lambdaQuery()
                        .select(ActivityUser::getUserStatus)
                        .eq(ActivityUser::getActivityId, activityId)
                        .eq(ActivityUser::getUserId, userId)
        );
        // 设置用户报名状态（存在记录即视为已报名）
        activityDetailVo.setSigned(activityUser != null);
        // 设置实际参与状态（仅在已报名基础上判断）
        activityDetailVo.setJoined(activityUser != null
                && UserPartStatus.CHECKED_IN.getValue().equals(activityUser.getUserStatus()));
        return R.ok(activityDetailVo);
    }

    @Override
    public R<ActivityReportVo> getActivityReport(Long activityId) {
        ActivityReportVo activityReportVo = new ActivityReportVo();
        Activity activity = baseMapper.selectById(activityId);
        BeanUtils.copyProperties(activity, activityReportVo);
        long createUserId = activity.getCreatedUserid();
        R<LoginUser> userResult = remoteUserService.infoByUserId(createUserId);
        if (userResult == null || !Objects.equals(userResult.getCode(), "200") || userResult.getData() == null) {
            log.error("查看活动简报时，调用ruoyi用户模块失败");
            return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
        }
        SysUser user = userResult.getData().getSysUser();
        String phone = user.getPhonenumber();
        if (StringUtils.isBlank(phone)) {
            log.error("查看活动简报时，调用ruoyi用户模块取的数据中手机号为空");
            return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
        }
        activityReportVo.setPicture(fileFeignService.getPhotoUrl(activity.getPicture(), phone).getData());
        activityReportVo.setActivityId(activity.getId());
        activityReportVo.setStartTime(activity.getStartTime().toString());
        activityReportVo.setEndTime(ConvertUtils.safeToString(activity.getEndTime()));
        if (activity.getEndTime() != null) {
            activityReportVo.setUsedTime(Math.toIntExact(Duration.between(activity.getStartTime(), activity.getEndTime()).toHours()));
        } else {
            activityReportVo.setUsedTime(Math.toIntExact(Duration.between(activity.getStartTime(), LocalDateTime.now()).toHours()));
        }
        activityReportVo.setSigApplicants(getSignedApplicantsCount(activityId));
        activityReportVo.setSigWorkers(getRoleBasedSignedCount(activityId, UserRoleEnum.WORKER.getValue()));
        activityReportVo.setSigEnterprises(getRoleBasedSignedCount(activityId, UserRoleEnum.ORGANIZATION.getValue()));
        activityReportVo.setAttApplicants(getAttendedUsersCount(activityId, null));
        activityReportVo.setAttWorkers(getAttendedRoleBasedCount(activityId, UserRoleEnum.WORKER.getValue()));
        activityReportVo.setAttEnterprises(getAttendedRoleBasedCount(activityId, UserRoleEnum.ORGANIZATION.getValue()));
        activityReportVo.setPositiveRating(calculatePositiveRating(activityId));
        activityReportVo.setParticipationRate(calculateParticipationRate(
                activityReportVo.getAttApplicants(),
                activityReportVo.getSigApplicants()
        ));
        List<ActivityReportItem> reports = getActivityReports(activityId);
        int activityDetailCount = (int) reports.stream()
                .filter(report -> Objects.equals(report.getType(), ReportTypeEnum.ACTIVITY_DETAIL.getValue()))
                .count();
        int activityActivistCount = (int) reports.stream()
                .filter(report -> Objects.equals(report.getType(), ReportTypeEnum.ACTIVITY_ACTIVIST.getValue()))
                .count();
        activityReportVo.setActivityDetailCount(activityDetailCount);
        activityReportVo.setActivityActivistCount(activityActivistCount);
        List<ReportItem> items = reports.stream()
                .map(report -> convertToReportItem(report, phone))
                .toList();
        activityReportVo.setReportItems(items);
        return R.ok(activityReportVo);
    }

    @Override
    @Transactional
    public R<String> publishActivity(ActivityDto activityDto) {
        Activity activity = new Activity();
        BeanUtils.copyProperties(activityDto, activity);
        activity.setStatus("published"); // 活动状态
        activity.setEndTime(null);
        activity.setQrcode(""); // 初始化为空
        long userId = StpUtil.getLoginIdAsLong();
        activity.setCreatedUserid(userId);
        if (baseMapper.insert(activity) <= 0) {
            return R.fail(ApiResponse.PUBLISH_ACTIVITY_FAILED.getCode(), ApiResponse.PUBLISH_ACTIVITY_FAILED.getMsg());
        }
        String phone = null;
        try {
            R<LoginUser> userResult = remoteUserService.infoByUserId(userId);
            if (userResult == null || !Objects.equals(userResult.getCode(), "200") || userResult.getData() == null) {
                log.error("发布活动时，调用ruoyi用户模块失败");
                return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
            }
            SysUser user = userResult.getData().getSysUser();
            phone = user.getPhonenumber();
            if (StringUtils.isBlank(phone)) {
                log.error("发布活动时，调用ruoyi用户模块取得数据中手机号为空");
                return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
            }
            String qrContent = String.valueOf(activity.getId());
            byte[] qrCodeBytes = generateQrCode(qrContent);
            // 转换为MultipartFile
            MultipartFile qrCodeFile = new FileUploadHelper.MockMultipartFile(
                    "file",
                    "qrcode_" + activity.getId() + ".png",
                    "image/png",
                    qrCodeBytes
            );
            R<String> uploadResult = fileFeignService.uploadFile(qrCodeFile, phone);
            if (uploadResult == null || !Objects.equals(uploadResult.getCode(), "200") || userResult.getData() == null) {
                log.error("发布活动时，调用文件服务返回数据中文件名为空");
                return R.fail(ApiResponse.SYSTEM_ERROR.getCode(), ApiResponse.SYSTEM_ERROR.getMsg());
            }
            String fileName = uploadResult.getData();
            activity.setQrcode(fileName);
            if (baseMapper.updateById(activity) <= 0) {
                log.error("更新qrcode失败");
                R<Object> response = fileFeignService.deleteFile(fileName, phone);
                if (!Objects.equals(response.getCode(), "200")) {
                    log.error("OSS删除失败 | 路径:{} | 原因:{}", fileName, response.getMsg());
                    return R.fail(ApiResponse.PUBLISH_ACTIVITY_FAILED.getCode(), ApiResponse.PUBLISH_ACTIVITY_FAILED.getMsg());
                }
                return R.fail(ApiResponse.PUBLISH_ACTIVITY_FAILED.getCode(), ApiResponse.PUBLISH_ACTIVITY_FAILED.getMsg());
            }
        } catch (Exception e) {
            log.error("发布活动失败");
            return R.fail(ApiResponse.PUBLISH_ACTIVITY_FAILED.getCode(), ApiResponse.PUBLISH_ACTIVITY_FAILED.getMsg());
        }
        return R.ok(String.valueOf(activity.getId()));
    }

    public byte[] generateQrCode(String content) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, 200, 200);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    @Override
    public R<ReportVo> publishReport(ReportDto reportDto, Long activityId) {
        ActivityReportItem reportItem = new ActivityReportItem();
        // 设置基础字段
        reportItem.setActivityId(activityId);
        reportItem.setDescription(reportDto.getDescription());
        reportItem.setType(reportDto.getType());
        // 设置时间字段（统一用当前时间）
        LocalDateTime now = LocalDateTime.now();
        reportItem.setRecordTime(now);
        reportItem.setCreateTime(now);
        reportItem.setUpdateTime(now);
        // 注入附件URL（根据total数量循环注入）
        List<String> attachments = reportDto.getAttachmentUrls();
        if (attachments != null && !attachments.isEmpty()) {
            // 生成索引流（最多6个）
            IntStream.range(0, Math.min(attachments.size(), 6))
                    .forEach(i -> {
                        switch (i) {
                            case 0 -> reportItem.setAttachment1(attachments.get(i));
                            case 1 -> reportItem.setAttachment2(attachments.get(i));
                            case 2 -> reportItem.setAttachment3(attachments.get(i));
                            case 3 -> reportItem.setAttachment4(attachments.get(i));
                            case 4 -> reportItem.setAttachment5(attachments.get(i));
                            case 5 -> reportItem.setAttachment6(attachments.get(i));
                        }
                    });
        }
        try {
            if (activityReportMapper.insert(reportItem) > 0) {
                ReportVo reportVo = new ReportVo();
                reportVo.setRecordTime(String.valueOf(reportItem.getRecordTime()));
                BeanUtils.copyProperties(reportItem, reportVo);
                return R.ok(reportVo);
            }
        }catch(Exception e) {
            if (attachments != null) {
                //失败后清理OSS数据
                long userId = StpUtil.getLoginIdAsLong();
                R<LoginUser> userResult = remoteUserService.infoByUserId(userId);
                if (userResult == null || !Objects.equals(userResult.getCode(), "200") || userResult.getData() == null) {
                    log.error("发布简报时，调用ruoyi用户模块失败");
                    return R.fail(ApiResponse.PUBLISH_REPORT_FAILED.getCode(), ApiResponse.PUBLISH_REPORT_FAILED.getMsg());
                }
                SysUser user = userResult.getData().getSysUser();
                String phone = user.getPhonenumber();
                if (StringUtils.isBlank(phone)) {
                    log.error("发布简报时，调用ruoyi用户模块取得数据中手机号为空");
                    return R.fail(ApiResponse.PUBLISH_REPORT_FAILED.getCode(), ApiResponse.PUBLISH_REPORT_FAILED.getMsg());
                }
                for (String attachment : attachments) {
                    try {
                        R<Object> response = fileFeignService.deleteFile(attachment, phone);
                        if (!Objects.equals(response.getCode(), "200")) {
                            log.error("OSS删除失败 | 路径:{} | 原因:{}", attachment, response.getMsg());
                            return R.fail(ApiResponse.PUBLISH_REPORT_FAILED.getCode(), ApiResponse.PUBLISH_REPORT_FAILED.getMsg());
                        }
                    } catch (Exception ex) {
                        log.error("删除附件时发生异常", ex);
                        return R.fail(ApiResponse.PUBLISH_REPORT_FAILED.getCode(), ApiResponse.PUBLISH_REPORT_FAILED.getMsg());
                    }
                }
            }
        }
        return R.fail(ApiResponse.PUBLISH_REPORT_FAILED.getCode(), ApiResponse.PUBLISH_REPORT_FAILED.getMsg());
    }

    @Override
    public CommentVo getActivityComments(Long activityId) {
        CommentVo commentVo = new CommentVo();
        // 第一部分：查询优化建议数据
        List<CommentItem> suggestions = getActivitySuggestions(activityId);
        if (suggestions != null) {
            commentVo.setTotal(suggestions.size());
            commentVo.setList(suggestions);
        }
        // 第二部分：计算评价率和好评率
        calculateRatingRates(activityId, commentVo);
        return commentVo;
    }

    @Override
    public R<String> startActivity(Long activityId) {
        Activity activity = baseMapper.selectById(activityId);
        if (activity == null) {
            return R.fail(ApiResponse.ACTIVITY_NOT_EXIST.getCode(), ApiResponse.ACTIVITY_NOT_EXIST.getMsg());
        }
        //检查登录用户有无权限修改活动状态
        long createUserId = activity.getCreatedUserid();
        if (createUserId != StpUtil.getLoginIdAsLong()) {
            return R.fail("您不是该活动的发布者");
        }
        if (!ActivityStatusEnum.PUBLISHED.getValue().equals(activity.getStatus())) {
            return R.fail(ApiResponse.ACTIVITY_STATUS_INCORRECT.getCode(), ApiResponse.ACTIVITY_STATUS_INCORRECT.getMsg());
        }
        // 更新状态
        activity.setStatus(ActivityStatusEnum.STARTED.getValue());
        if (baseMapper.updateById(activity) > 0) {
            return R.ok(activity.getStatus());
        }
        return R.fail(ApiResponse.STARTED_ACTIVITY_FAILED.getCode(), ApiResponse.STARTED_ACTIVITY_FAILED.getMsg());
    }

    @Override
    public R<String> endActivity(Long activityId) {
        Activity activity = baseMapper.selectById(activityId);
        if (activity == null) {
            return R.fail(ApiResponse.ACTIVITY_NOT_EXIST.getCode(), ApiResponse.ACTIVITY_NOT_EXIST.getMsg());
        }
        //检查登录用户有无权限修改活动状态
        long createUserId = activity.getCreatedUserid();
        if (createUserId != StpUtil.getLoginIdAsLong()) {
            return R.fail("您不是该活动的发布者");
        }
        // 状态校验
        if (!ActivityStatusEnum.STARTED.getValue().equals(activity.getStatus())) {
            return R.fail(ApiResponse.ACTIVITY_STATUS_INCORRECT.getCode(), ApiResponse.ACTIVITY_STATUS_INCORRECT.getMsg());
        }
        // 更新状态
        activity.setStatus(ActivityStatusEnum.ENDED.getValue());
        activity.setEndTime(LocalDateTime.now());
        if (baseMapper.updateById(activity) > 0) {
            return R.ok(activity.getStatus());
        }
        return R.fail(ApiResponse.STARTED_ACTIVITY_FAILED.getCode(), ApiResponse.STARTED_ACTIVITY_FAILED.getMsg());
    }

    @Override
    public PageResult<ActivityBrief> getActivityList(String tab, String status, String villageCode,
                                                     Integer page, Integer pageSize) throws Exception {
        if (tab == null) {
            tab = "a";
        }
        long userId = StpUtil.getLoginIdAsLong();
        LoginUser loginUser = remoteUserService.infoByUserId(userId).getData();
        List<String> roles = loginUser.getRoles().stream().toList();
        String userRole = ConvertUtils.getCurrentUserRole(roles);
        boolean isVillageAccount = UserRoleEnum.VILLAGE.getValue().equals(userRole);
        if (status != null && Arrays.stream(ActivityStatusEnum.values())
                .noneMatch(s -> s.getValue().equalsIgnoreCase(status))) {
            throw new IllegalArgumentException("非法的状态参数: " + status);
        }
        // 处理分页参数
        int currentPage = (page == null || page < 1) ? 1 : page;
        int currentPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 50 : pageSize;
        int offset = (currentPage - 1) * currentPageSize;
        List<ActivityBrief> activityBriefList = activityMapper.selectCombinedActivities(
                isVillageAccount,
                tab,
                status,
                villageCode,
                userId,
                offset,
                currentPageSize
        );
        int total = activityBriefList.isEmpty() ? 0 : activityBriefList.get(0).getTotal();
        return new PageResult<>(total, currentPage, currentPageSize, userRole, activityBriefList);
    }

    @Override
    public R<VillageLocationVo> getLocation(String villageCode) {
        //根据villageCode查询village表得到villageCode和villageName
        /*VillageLocationVo villageLocationVo = villageMapper.selectNameByCode(villageCode);
        return R.ok(villageLocationVo);*/
        // 目前因为没有经纬度和社区village对应的逻辑，
        // 且前端调用地图SDK得到的地理信息只能定位到street，
        // 所以暂时根据villageCode前9位查询street表得到streetCode和streetName

        Street street = streetMapper.selectOne(
                new LambdaQueryWrapper<Street>()
                        .eq(Street::getCode, villageCode.substring(0, 9))
        );
        if (street == null) {
            return R.fail("未找到该街道");
        }
        VillageLocationVo villageLocationVo = new VillageLocationVo();
        villageLocationVo.setVillageCode(String.valueOf(street.getCode()));
        villageLocationVo.setVillageName(street.getName());
        return R.ok(villageLocationVo);
    }


    private void calculateRatingRates(Long activityId, CommentVo commentVo) {
        // 获取统计结果
        CommentStats stats = activityUserMapper.selectCommentStats(activityId);
        // 计算好评率
        if (stats.getTotalComments() > 0) {
            commentVo.setPositiveRating((stats.getPositiveComments().doubleValue() / stats.getTotalComments()) * 100);
        } else {
            commentVo.setPositiveRating(0.0);
        }
        // 计算参与评价率
        if (stats.getCheckedInUsers() > 0) {
            commentVo.setReviewRate((stats.getTotalComments().doubleValue() / stats.getCheckedInUsers()) * 5.0);
        } else {
            commentVo.setReviewRate(0.0);
        }
    }

    private List<CommentItem> getActivitySuggestions(Long activityId) {
        List<ActivityUser> activityUsers = activityUserMapper.selectList(
                new LambdaQueryWrapper<ActivityUser>()
                        .eq(ActivityUser::getActivityId, activityId)
                        .select(
                                ActivityUser::getUserId,  // 确保查询包含 userid
                                ActivityUser::getSuggestion,
                                ActivityUser::getCreateTime
                        )
        );
        if (CollectionUtils.isEmpty(activityUsers)) {
            return Collections.emptyList();
        }
        // 2. 提取所有 userid 并去重
        Set<Long> userIds = activityUsers.stream()
                .map(ActivityUser::getUserId)
                .collect(Collectors.toSet());
        List<UserInfoByIdVo> userInfos = Collections.emptyList();
        try {
            R<List<UserInfoByIdVo>> result = userFeignService.getUserListByIds(new ArrayList<>(userIds));
            if (result != null && Objects.equals(result.getCode(), "200") && !CollectionUtils.isEmpty(result.getData())) {
                userInfos = result.getData();
            } else {
                log.error("调用用户模块接口失败, activityId={}, code={}", activityId, result != null ? result.getCode() : "N/A");
                return null;
            }
        } catch (Exception e) {
            log.error("调用用户模块接口抛出异常, activityId={}", activityId, e);
            return null;
        }
        // 4. 构建用户信息缓存Map（ID -> 用户信息）
        Map<Long, UserInfoByIdVo> userInfoMap = userInfos.stream()
                .collect(Collectors.toMap(UserInfoByIdVo::getUserId, Function.identity()));
        // 5. 合并数据生成CommentItem列表
        return activityUsers.stream()
                .map(activityUser -> {
                    CommentItem item = new CommentItem();
                    item.setUserId(activityUser.getUserId());
                    item.setSuggestion(activityUser.getSuggestion());
                    item.setCreateTime(activityUser.getCreateTime());
                    // 获取用户名和头像，若用户信息不存在则设为默认值
                    UserInfoByIdVo userInfo = userInfoMap.get(activityUser.getUserId());
                    item.setUserName(userInfo != null ? userInfo.getUserName() : "未知用户");
                    item.setAvatar(userInfo != null ? userInfo.getAvatar() : "");
                    return item;
                })
                .collect(Collectors.toList());
    }

    public Double calculatePositiveRating(Long activityId) {
        PositiveRatingResult result = activityUserMapper.getPositiveRatingResult(activityId);
        if (result.getTotalCount() == 0) {
            return 0.0;
        }
        return (result.getPositiveCount().doubleValue() / result.getTotalCount().doubleValue()) * 100;
    }

    // 获取总报名人数
    private int getSignedApplicantsCount(Long activityId) {
        return executeCountQuery(
                new LambdaQueryWrapper<ActivityUser>()  // 显式创建LambdaQueryWrapper
                        .eq(ActivityUser::getActivityId, activityId)
        );
    }

    // 获取按角色筛选的报名人数（社工/企业）
    private int getRoleBasedSignedCount(Long activityId, String roleName) {
        return executeCountQuery(
                new LambdaQueryWrapper<ActivityUser>()
                        .eq(ActivityUser::getActivityId, activityId)
                        .eq(ActivityUser::getRoleName, roleName)
        );
    }

    // 获取已参与人数（可传角色过滤）
    private int getAttendedUsersCount(Long activityId, @Nullable String roleName) {
        LambdaQueryWrapper<ActivityUser> wrapper = new LambdaQueryWrapper<>(); // 显式实例化
        wrapper.eq(ActivityUser::getActivityId, activityId)
                .eq(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN.getValue());

        if (roleName != null) {
            wrapper.eq(ActivityUser::getRoleName, roleName);
        }
        return executeCountQuery(wrapper);
    }

    // 获取角色分类的已参与人数（社工/企业）
    private int getAttendedRoleBasedCount(Long activityId, String roleName) {
        return getAttendedUsersCount(activityId, roleName);
    }

    // 通用计数查询方法
    private int executeCountQuery(LambdaQueryWrapper<ActivityUser> wrapper) {
        return Math.toIntExact(activityUserMapper.selectCount(wrapper));
    }

    // 计算参与率
    private double calculateParticipationRate(int attended, int signed) {
        return signed == 0 ? 0.0 : (double) attended / signed * 100;
    }

    private List<ActivityReportItem> getActivityReports(Long activityId) {
        LambdaQueryWrapper<ActivityReportItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(
                        ActivityReportItem::getActivityId,
                        ActivityReportItem::getRecordTime,
                        ActivityReportItem::getType,
                        ActivityReportItem::getDescription,
                        ActivityReportItem::getAttachment1,
                        ActivityReportItem::getAttachment2,
                        ActivityReportItem::getAttachment3,
                        ActivityReportItem::getAttachment4,
                        ActivityReportItem::getAttachment5,
                        ActivityReportItem::getAttachment6
                )
                .eq(ActivityReportItem::getActivityId, activityId)
                .orderByDesc(ActivityReportItem::getRecordTime);

        return activityReportMapper.selectList(wrapper);
    }

    private ReportItem convertToReportItem(ActivityReportItem report, String phone) {
        ReportItem item = new ReportItem();
        BeanUtils.copyProperties(report, item);
        // 提取附件文件名
        List<String> fileNames = Stream.of(
                        report.getAttachment1(),
                        report.getAttachment2(),
                        report.getAttachment3(),
                        report.getAttachment4(),
                        report.getAttachment5(),
                        report.getAttachment6()
                )
                .filter(Objects::nonNull)
                .filter(name -> !name.isEmpty())
                .toList();
        // 转换为URL
        List<String> urls = fileNames.stream()
                .map(fileName -> {
                    try {
                        return fileFeignService.getPhotoUrl(fileName, phone).getData();
                    } catch (Exception e) {
                        log.error("获取附件URL失败 fileName={}", fileName, e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        item.setAttachmentUrls(urls);
        return item;
    }

}