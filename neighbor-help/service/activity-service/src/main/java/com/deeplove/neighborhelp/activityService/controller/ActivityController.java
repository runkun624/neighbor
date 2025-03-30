package com.deeplove.neighborhelp.activityService.controller;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.domain.dto.ActivityDto;
import com.deeplove.neighborhelp.activityService.domain.dto.ReportDto;
import com.deeplove.neighborhelp.activityService.domain.query.PageResult;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityDetailVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityListVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityReportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.CommentVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ReportVo;
import com.deeplove.neighborhelp.activityService.interfaces.IController.IActivityController;
import com.deeplove.neighborhelp.activityService.service.IActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.R;

/**
 * @className ActivityController
 * @description 定义活动管理的公共接口以及社区特有接口
 * @Version 1.0
 */
@RestController
public class ActivityController implements IActivityController {

    @Autowired
    private IActivityService activityService;

    @Override
    public R<ActivityDetailVo> getActivityDetail(Long activityId) {
        ActivityDetailVo activityDetail = activityService.getActivityDetail(activityId);
        return R.ok(activityDetail);
    }

    @Override
    public R<ActivityReportVo> getActivityReport(Long activityId) {
        ActivityReportVo activityReportVo = activityService.getActivityReport(activityId);
        return R.ok(activityReportVo);
    }

    @Override
    public R<String> publishActivity(ActivityDto activityDto) {
        String activityId = activityService.publishActivity(activityDto);
        if(activityId==null){
            return R.fail(ApiResponse.PUBLISH_ACTIVITY_FAILED.getCode(), ApiResponse.PUBLISH_ACTIVITY_FAILED.getMsg());
        }
        return R.ok(activityId);
    }

    @Override
    public R<ReportVo> publishReport(ReportDto reportDto, Long activityId) {
        ReportVo reportVo = activityService.publishReport(reportDto, activityId);
        if(reportVo != null){
            return R.ok(reportVo);
        }
        return R.fail(ApiResponse.PUBLISH_REPORT_FAILED.getCode(), ApiResponse.PUBLISH_REPORT_FAILED.getMsg());
    }

    @Override
    public R<CommentVo> getActivityComments(Long activityId) {
        CommentVo commentVo = activityService.getActivityComments(activityId);
        return R.ok(commentVo);
    }

    @Override
    public R<String> startActivity(Long activityId) {

            String newStatus = activityService.startActivity(activityId);
            if(newStatus != null){
                return R.ok(newStatus);
            }
            return R.fail(ApiResponse.STARTED_ACTIVITY_FAILED.getCode(), ApiResponse.STARTED_ACTIVITY_FAILED.getMsg());
    }

    @Override
    public R<String> endActivity(Long activityId) {
        String newStatus = activityService.endActivity(activityId);
        if(newStatus != null){
            return R.ok(newStatus);
        }
        return R.fail(ApiResponse.STARTED_ACTIVITY_FAILED.getCode(), ApiResponse.STARTED_ACTIVITY_FAILED.getMsg());
    }

    @Override
    public R<PageResult<ActivityListVo>> getActivityList(Integer tab, String status, String villageCode, Integer page, Integer pageSize) throws Exception {
        if (page < 1 || pageSize < 1) {
            throw new IllegalArgumentException("分页参数非法");
        }
        return R.ok(
                activityService.getActivityList(tab, status, villageCode, page, pageSize)
        );
    }
}