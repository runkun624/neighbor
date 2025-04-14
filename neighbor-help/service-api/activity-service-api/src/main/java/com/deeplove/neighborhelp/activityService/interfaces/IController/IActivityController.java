package com.deeplove.neighborhelp.activityService.interfaces.IController;

import com.deeplove.neighborhelp.activityService.domain.dto.ActivityDto;
import com.deeplove.neighborhelp.activityService.domain.dto.ReportDto;
import com.deeplove.neighborhelp.activityService.domain.query.ActivityBrief;
import com.deeplove.neighborhelp.activityService.domain.query.PageResult;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityDetailVo;
//import com.deeplove.neighborhelp.activityService.domain.vo.ActivityListVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ActivityReportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.CommentVo;
import com.deeplove.neighborhelp.activityService.domain.vo.ReportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.VillageLocationVo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.R;

/**
 * @author 邹璞
 * @className IActivityManagerController
 * @description 定义活动管理的公共接口以及社区特有接口
 * @date 2025/3/25 下午8:48
 * @Version 1.0
 */
@RestController
@RequestMapping("/activity")
public interface IActivityController {

	/**
	 * 获取活动详情
	 * 除用户身份、登录token外接口测试成功
	 * @param activityId 活动ID
	 * @return R<ActivityDetailVo> R统一包装、活动详情Vo
	 */
	@GetMapping("/detail/{activityId}")
	R<ActivityDetailVo> getActivityDetail(@PathVariable("activityId") Long activityId) throws InterruptedException;

	/**
	 * 获取活动简报详情
	 * 除数据外接口测试成功
	 * @param activityId
	 * @return
	 */
	@GetMapping("/report")
	R<ActivityReportVo> getActivityReport(@RequestParam("activityId") Long activityId);

	/**
	 * 发布活动
	 * 除用户身份、登录token外接口测试成功
	 * @param activityDto
	 * @return
	 */
	@PostMapping
	R<String> publishActivity(@RequestBody ActivityDto activityDto);

    /**
     * 发布活动简报
     * 接口测试结束
     * @param reportDto
     * @param activityId
     * @return
     */
    @PostMapping("/report")
	R<ReportVo> publishReport(@RequestBody ReportDto reportDto, @RequestParam("activityId") Long activityId);
	/**
	 * 查询活动评价详情
	 * 涉及模块间接口调用，接口测试失败
	 * @param activityId 活动ID
	 * @return 评价详情数据
	 */
	@GetMapping("/comment")
	R<CommentVo> getActivityComments(@RequestParam("activityId") Long activityId);
	/**
	 * 社区组织开始活动
	 * 接口测试完成
	 * @param activityId 活动ID
	 * @return 操作结果
	 */
	@PutMapping("/start")
	R<String> startActivity(@RequestParam("activityId") Long activityId);

	/**
	 * 社区组织结束活动
	 * 接口测试完成
	 * @param activityId 活动ID
	 * @return 操作结果
	 */
	@PutMapping("/end")
	R<String> endActivity(@RequestParam("activityId") Long activityId);

	/**
	 * 查看活动列表
	 *
	 * @param tab
	 * @param status
	 * @param villageCode
	 * @return
	 */
	@GetMapping()
	R<PageResult<ActivityBrief>> getActivityList(
			@RequestParam("tab") String tab,
			@RequestParam("status") String status,
			@RequestParam("villageCode") String villageCode,
			@RequestParam(defaultValue = "1",value="page") Integer page,
			@RequestParam(defaultValue = "100",value="pageSize") Integer pageSize
			) throws Exception;

	/**
	 * 获取发布活动地点（社区自己的code和社区名称）
	 * @return
	 */
	//TODO 获取发布活动地点（社区自己的code和社区名称）
	@GetMapping("/location")
	R<VillageLocationVo> getLocation(@RequestParam("villageCode") Long villageCode);

	/**
	 * 根据经纬度获取villagecode
	 * @param latitude
	 * @param longitude
	 * @return
	 */
	//TODO 根据经纬度获取villagecode
	@GetMapping("/villageCode")
	R<String> getVillageCode(@RequestParam("latitude") String latitude, @RequestParam("longitude") String longitude);

}