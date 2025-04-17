package com.deeplove.neighborhelp.activityService.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.activityService.domain.dto.ActivityDto;
import com.deeplove.neighborhelp.activityService.domain.dto.ReportDto;
import com.deeplove.neighborhelp.activityService.domain.po.Activity;
import com.deeplove.neighborhelp.activityService.domain.query.ActivityBrief;
import com.deeplove.neighborhelp.activityService.domain.query.PageResult;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityDetailVo;
//import com.deeplove.neighborhelp.activityService.domain.vo.ActivityListVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityReportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.CommentVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ReportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.VillageLocationVo;
import com.ruoyi.common.core.domain.R;

/**
 * @author 邹璞
 * @className IActivityService
 * @description 活动管理的公共接口以及社区特有接口  服务类
 * @date 2025/3/26 上午12:38
 * @Version 1.0
 */
public interface IActivityService extends IService<Activity> {

    /**
     * 获取活动详情
     * @param activityId 活动ID
     * @return ActivityDetailVo 活动详情
     */
    R<ActivityDetailVo> getActivityDetail(Long activityId) throws InterruptedException;

    /**
     *  获取活动简报信息
     * @param activityId
     * @return
     */
    R<ActivityReportVo> getActivityReport(Long activityId);

    /**
     * 发布活动
     *
     * @param activityDto
     * @return
     */
    R<String> publishActivity(ActivityDto activityDto);

    /**
     * 上传简报
     * @param reportDto
     * @param activityId
     * @return
     */

	R<ReportVo> publishReport(ReportDto reportDto, Long activityId);

    /**
     * 查看活动评价详情
     * @param activityId
     * @return
     */
    CommentVo getActivityComments(Long activityId);

    /**
     * 开始活动
     * @param activityId
     * @return
     */
	R<String> startActivity(Long activityId);

    /**
     * 结束活动
     * @param activityId
     * @return
     */
    R<String> endActivity(Long activityId);

    /**
     * 获取活动列表
     *
     * @param tab
     * @param status
     * @param villageCode
     * @return
     */
    PageResult<ActivityBrief> getActivityList(String tab, String status, String villageCode,
                                              Integer page, Integer pageSize) throws Exception;

    /**
     * 获取发布范围，发布范围为发布活动的社区名
     * @param villageCode
     * @return
     */
    R<VillageLocationVo> getLocation(String villageCode);

    /*R<String> getVillageCode(String latitude, String longitude);*/
}