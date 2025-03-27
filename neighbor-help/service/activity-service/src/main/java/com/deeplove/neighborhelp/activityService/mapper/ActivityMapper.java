package com.deeplove.neighborhelp.activityService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.activityService.domain.po.Activity;
import com.deeplove.neighborhelp.activityService.domain.query.PositiveRatingResult;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author 邹璞
 * @className ActivityMapper
 * @description 活动表 Mapper 接口
 * @date 2025/3/26 上午12:25
 * @Version 1.0
 */

@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {



}