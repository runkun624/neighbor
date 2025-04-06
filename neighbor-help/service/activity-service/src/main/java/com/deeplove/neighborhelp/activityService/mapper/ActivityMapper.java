package com.deeplove.neighborhelp.activityService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.activityService.domain.po.Activity;
import com.deeplove.neighborhelp.activityService.domain.query.ActivityBrief;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author 邹璞
 * @className ActivityMapper
 * @description 活动表 Mapper 接口
 * @date 2025/3/26 上午12:25
 * @Version 1.0
 */

@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {
	// Tab=0: 根据 village_code 和 status 查询社区活动
	List<ActivityBrief> selectSquareActivities(
			@Param("status") String status,
			@Param("villageCode") String villageCode,
			@Param("userId") Long userId,
			@Param("offset") int offset,
			@Param("pageSize") int pageSize
	);

	// Tab=1: 查询当前用户参与的活动（关联活动表和参与表）
	List<ActivityBrief> selectMyActivities(
			@Param("status") String status,
			@Param("userId") Long userId, // 当前用户ID
			@Param("offset") int offset,
			@Param("pageSize") int pageSize
	);

	// Tab=2: 查询当前用户发布的活动
	List<ActivityBrief> selectCreateActivities(
			@Param("status") String status,
			@Param("userId") Long userId,
			@Param("offset") int offset,
			@Param("pageSize") int pageSize
	);

	int selectActivityCount(
			@Param("tab") Integer tab,
			@Param("status") String status,
			@Param("villageCode") String villageCode,
			@Param("userId") Long userId
	);

	List<ActivityBrief> selectCombinedActivities(
			@Param("isVillageAccount") boolean isVillageAccount,
			@Param("tab") String tab,
			@Param("status") String status,
			@Param("villageCode") String villageCode,
			@Param("userId") long userId,
			@Param("offset") int offset,
			@Param("pageSize") int currentPageSize);
}