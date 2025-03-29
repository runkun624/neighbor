package com.deeplove.neighborhelp.activityService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.deeplove.neighborhelp.activityService.domain.dto.ActivityDto;
import com.deeplove.neighborhelp.activityService.domain.dto.ReportDto;
import com.deeplove.neighborhelp.activityService.domain.po.Activity;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityReportItem;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.domain.query.CommentItem;
import com.deeplove.neighborhelp.activityService.domain.query.CommentStats;
import com.deeplove.neighborhelp.activityService.domain.query.PositiveRatingResult;
import com.deeplove.neighborhelp.activityService.domain.query.ReportItem;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityDetailVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityReportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.CommentVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ReportVo;
import com.deeplove.neighborhelp.activityService.enums.ActivityStatusEnum;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.enums.UserRole;
import com.deeplove.neighborhelp.activityService.mapper.ActivityMapper;
import com.deeplove.neighborhelp.activityService.mapper.ActivityReportMapper;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
import com.deeplove.neighborhelp.activityService.service.IActivityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.activityService.service.OssService;
import com.deeplove.neighborhelp.activityService.util.ConvertUtils;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import lombok.extern.slf4j.XSlf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author 邹璞
 * @className ActivityServiceImpl
 * @description 活动管理的公共接口以及社区特有接口  服务实现类
 * @date 2025/3/26 上午12:38
 * @Version 1.0
 */

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {
    @Autowired
    private ActivityReportMapper activityReportMapper;
	@Autowired
	private ActivityUserMapper activityUserMapper;

    @Override
    public ActivityDetailVo getActivityDetail(Long activityId) {
        ActivityDetailVo activityDetailVo = new ActivityDetailVo();
        // 获取用户id，调用stpUtils工具类,
        // long userId = (long) StpUtil.getLoginId();
        //TODO 暂定3
        long userId=3;
        // 获取用户身份，查询...表
        //TODO 获取用户身份，调用其他模块接口，暂定为自定义
        String userRole = UserRole.USER;
        activityDetailVo.setUserRole(userRole);

        // 查询活动基本信息，查activity表，调用activityMapper方法
        Activity activity = baseMapper.selectById(activityId);
        //将activity 赋值给activityDetailVo（无已报名字段）
        BeanUtils.copyProperties(activity,activityDetailVo);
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
                && UserPartStatus.CHECKED_IN.equals(activityUser.getUserStatus()));
        return activityDetailVo;
    }

    @Override
    public ActivityReportVo getActivityReport(Long activityId) {
        ActivityReportVo activityReportVo = new ActivityReportVo();
        // 根据activiId获取活动详情
        Activity activity = baseMapper.selectById(activityId);
        //将activity 赋值给activityReportVo（无已报名字段）
        BeanUtils.copyProperties(activity,activityReportVo);
        //处理活动id和activityId字段名不同问题
        activityReportVo.setActivityId(activity.getId());
        //处理时间复制问题
        activityReportVo.setStartTime(activity.getStartTime().toString());
        //不处于已结束状态的活动其endtime字段为null，转换为空字符串
        activityReportVo.setEndTime(ConvertUtils.safeToString(activity.getEndTime()));
        //获取活动用时字段
        if(activity.getEndTime() != null){
            activityReportVo.setUsedTime(Math.toIntExact(Duration.between(activity.getStartTime(),activity.getEndTime()).toHours()));
        }else{
            //当前系统时间-开始时间
            activityReportVo.setUsedTime(Math.toIntExact(Duration.between(activity.getStartTime(),LocalDateTime.now()).toHours()));
        }
        // 获取已报名人数字段
        activityReportVo.setSigApplicants(Math.toIntExact(activityUserMapper.selectCount(
                Wrappers.<ActivityUser>lambdaQuery()
                        .eq(ActivityUser::getActivityId, activityReportVo.getActivityId())
        )));
        // 获取已报名社工字段
        activityReportVo.setSigWorkers(Math.toIntExact(activityUserMapper.selectCount(
                Wrappers.<ActivityUser>lambdaQuery()
                        .eq(ActivityUser::getActivityId, activityReportVo.getActivityId())
                        .eq(ActivityUser::getRoleName, UserRole.WORKER)
        )));
        // 获取已报名爱心企业字段
        activityReportVo.setSigEnterprises(Math.toIntExact(activityUserMapper.selectCount(
                Wrappers.<ActivityUser>lambdaQuery()
                        .eq(ActivityUser::getActivityId, activityReportVo.getActivityId())
                        .eq(ActivityUser::getRoleName, UserRole.ORGANIZATION)
        )));
        // 获取已参与人员字段
        activityReportVo.setAttApplicants(Math.toIntExact(activityUserMapper.selectCount(
                Wrappers.<ActivityUser>lambdaQuery()
                        .eq(ActivityUser::getActivityId, activityReportVo.getActivityId())
                        .eq(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN)
        )));
        // 获取已参与社工字段
        activityReportVo.setAttWorkers(Math.toIntExact(activityUserMapper.selectCount(
                Wrappers.<ActivityUser>lambdaQuery()
                        .eq(ActivityUser::getActivityId, activityReportVo.getActivityId())
                        .eq(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN)
                        .eq(ActivityUser::getRoleName, UserRole.WORKER)
        )));
        // 获取已参与爱心企业字段
        activityReportVo.setAttEnterprises(Math.toIntExact(activityUserMapper.selectCount(
                Wrappers.<ActivityUser>lambdaQuery()
                        .eq(ActivityUser::getActivityId, activityReportVo.getActivityId())
                        .eq(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN)
                        .eq(ActivityUser::getRoleName, UserRole.ORGANIZATION)
        )));
        // 获取好评率字段
        activityReportVo.setPositiveRating(calculatePositiveRating(activityId));
        // 获取参与率字段
        if(activityReportVo.getSigApplicants() == 0) {
            activityReportVo.setParticipationRate(0.0);
        } else {
            activityReportVo.setParticipationRate((double) (activityReportVo.getAttApplicants() / activityReportVo.getSigApplicants() * 100));
        }
        //获取简报列表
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
                ).eq(ActivityReportItem::getActivityId, activityId)
                .orderByDesc(ActivityReportItem::getRecordTime);
        List<ActivityReportItem> reports = activityReportMapper.selectList(wrapper);
        // 3. 转换为 ReportItem 并合并附件
        List<ReportItem> items=reports.stream().map(report -> {
            ReportItem item = new ReportItem();
            BeanUtils.copyProperties(report, item); // 复制公共字段
            item.setAttachmentUrls(report.getAttachmentUrls()); // 合并附件
            return item;
        }).toList();
        activityReportVo.setReportItems(items);

        return activityReportVo;
    }

    @Override
    public String publishActivity(ActivityDto activityDto) {
        // 实现发布活动业务需求
        // 1. 创建活动实体
        Activity activity = new Activity();
        // 2. 复制基础字段
        BeanUtils.copyProperties(activityDto, activity);
        // 3. 补充系统字段
        activity.setStatus("published"); // 活动状态
        activity.setEndTime(null);
        activity.setCreateTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        //补充签到二维码url
        //TODO 目前这个字段无用
        activity.setQrcode("http");
        //TODO userid暂定为5
        activity.setCreatedUserid(5L);
        //activity.setCreatedUserid((Long) StpUtil.getLoginId()); // 获取当前登录用户（社区账号）ID
        // 4. 插入数据库
        try {
            if (baseMapper.insert(activity) > 0) {
                // 5. 返回成功结果
                return String.valueOf(activity.getId());
            }
        } catch (Exception e) {
            log.error("ERROR", e);
        }
        //TODO 实现异步删除OSS数据
        // 6. 失败处理 - 异步清理 OSS 数据
        asyncDeleteOssData(activityDto.getPicture());
        // 7. 返回空
        return null;
    }

    @Override
    public ReportVo publishReport(ReportDto reportDto, Long activityId) {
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
        for (int i = 0; i < reportDto.getTotal() && i < 6; i++) { // 最多支持6个附件
            switch (i) {
                case 0: reportItem.setAttachment1(attachments.get(i)); break;
                case 1: reportItem.setAttachment2(attachments.get(i)); break;
                case 2: reportItem.setAttachment3(attachments.get(i)); break;
                case 3: reportItem.setAttachment4(attachments.get(i)); break;
                case 4: reportItem.setAttachment5(attachments.get(i)); break;
                case 5: reportItem.setAttachment6(attachments.get(i)); break;
            }
        }

        try {
            // 插入数据库
            if (activityReportMapper.insert(reportItem) > 0) {
                ReportVo reportVo = new ReportVo();
                reportVo.setRecordTime(String.valueOf(reportItem.getRecordTime()));
                BeanUtils.copyProperties(reportItem, reportVo);
                return reportVo;
            }
        } catch (Exception e) {
            //log.error("简报发布失败",e);
            e.printStackTrace();
        }
        //TODO 实现异步删除OSS数据
        // 失败时清理OSS数据（同步删除）
        deleteAttachmentsFromOSS(attachments);
        return null;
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
    public String startActivity(Long activityId) {
        Activity activity = baseMapper.selectById(activityId);
        if (activity == null) {
            return null;
        }
        // 状态校验
        if (!ActivityStatusEnum.PUBLISHED.getValue().equals(activity.getStatus())) {
            return null;
        }
        // 更新状态
        activity.setStatus(ActivityStatusEnum.STARTED.getValue());
        activity.setUpdateTime(LocalDateTime.now());

        if (baseMapper.updateById(activity) > 0) {
            return activity.getStatus();
        }
        return null;
    }

    @Override
    public String endActivity(Long activityId) {
        Activity activity = baseMapper.selectById(activityId);
        if (activity == null) {
            return null;
        }
        // 状态校验
        if (!ActivityStatusEnum.STARTED.getValue().equals(activity.getStatus())) {
            return null;
        }
        // 更新状态
        activity.setStatus(ActivityStatusEnum.ENDED.getValue());
        activity.setUpdateTime(LocalDateTime.now());

        if (baseMapper.updateById(activity) > 0) {
            return activity.getStatus();
        }
        return null;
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
        //TODO 联表查询不可取，后续换成模块接口调用
//        return activityUserMapper.selectSuggestions(activityId).stream()
//                .map(item -> {
//                    CommentItem vo = new CommentItem();
//                    BeanUtils.copyProperties(item, vo);
//                    // 直接使用数据库查询的LocalDateTime
//                    return vo;
//                }).collect(Collectors.toList());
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
        //根据userid调用用户模块接口查询用户名和头像

        return null;
    }

    @Async
    public void deleteAttachmentsFromOSS(List<String> attachments) {
        OssService ossService = new OssServiceImpl(); // 建议通过@Autowired注入
        for (String attachment : attachments) {
            try {
                ossService.delete(attachment);
            } catch (Exception e) {
                log.error("OSS附件删除失败",e);
            }
        }
    }


    public Double calculatePositiveRating(Long activityId) {
        PositiveRatingResult result = activityUserMapper.getPositiveRatingResult(activityId);
        if (result.getTotalCount() == 0) {
            return 0.0;
        }
        return (result.getPositiveCount().doubleValue() / result.getTotalCount().doubleValue()) * 100;
    }
    /**
     * 异步删除 OSS 数据
     */
    @Async
    public void asyncDeleteOssData(String ossPath) {
        try {
           OssService ossService = new OssServiceImpl();
            ossService.delete(ossPath);

        } catch (Exception e) {
            log.error("OSS 数据清理失败");
        }
    }
    private Map<Long, String> getUserInfoMap(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        //TODO user-service模块或ruoyi-api-system模块没有提供批量查询用户名和头像的接口
        //2. 调用用户服务批量接口
//        List<UserInfo> userInfos = userServiceClient.batchGetUserInfo(new ArrayList<>(userIds));
//
//// 3. 转换为 Map<userId, UserInfo>
//        Map<Long, UserInfo> userInfoMap = userInfos.stream()
//                .collect(Collectors.toMap(UserInfo::getUserId, Function.identity()));
//
//// 4. 合并数据到 ActivityUser 对象
//        List<CommentItem> commentItems = activityUsers.stream()
//                .map(activityUser -> {
//                    CommentItem item = new CommentItem();
//                    BeanUtils.copyProperties(activityUser, item);
//
//                    // 填充用户信息
//                    UserInfo userInfo = userInfoMap.get(activityUser.getUserId());
//                    if (userInfo != null) {
//                        item.setUsername(userInfo.getUsername());
//                        item.setAvatar(userInfo.getAvatar());
//                    } else {
//                        item.setUsername("未知用户");
//                        item.setAvatar("default-avatar.png");
//                    }
//                    return item;
//                })
//                .collect(Collectors.toList());
        return null;
    }
}