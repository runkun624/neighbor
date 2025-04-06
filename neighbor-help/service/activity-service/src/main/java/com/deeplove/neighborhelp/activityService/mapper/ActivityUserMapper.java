package com.deeplove.neighborhelp.activityService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.domain.query.CommentItem;
import com.deeplove.neighborhelp.activityService.domain.query.CommentStats;
import com.deeplove.neighborhelp.activityService.domain.query.PositiveRatingResult;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

/**
 * @author 邹璞
 * @className ActivityUserMapper
 * @description 活动参与人员表 Mapper 接口
 * @date 2025/3/26 上午12:42
 * @Version 1.0
 */
public interface ActivityUserMapper extends BaseMapper<ActivityUser> {
	//List<CommentItem> selectSuggestions(@Param("activityId") Long activityId);

	@Select("SELECT " +
			"  (SELECT COUNT(*) FROM activity_user WHERE comment = 'perfect' AND activity_id = #{activityId}) AS positiveCount, " +
			"  (SELECT COUNT(comment) FROM activity_user WHERE activity_id = #{activityId}) AS totalCount")
	PositiveRatingResult getPositiveRatingResult(@Param("activityId") Long activityId);

	/**
	 * 查询评价统计数据
	 */
	@Select("SELECT " +
			"(SELECT COUNT(*) FROM activity_user WHERE activity_id = #{activityId} AND comment = 'perfect') AS positive_comments, " +
			"(SELECT COUNT(comment) FROM activity_user WHERE activity_id = #{activityId}) AS total_comments, " +
			"(SELECT COUNT(*) FROM activity_user WHERE activity_id = #{activityId} AND user_status = 'checked_in') AS checked_in_users")
	CommentStats selectCommentStats(@Param("activityId") Long activityId);
}
