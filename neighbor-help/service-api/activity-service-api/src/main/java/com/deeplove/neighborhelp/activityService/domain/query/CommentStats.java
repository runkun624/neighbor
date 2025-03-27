package com.deeplove.neighborhelp.activityService.domain.query;

import lombok.Data;

/**
 * @author 邹璞
 * @className CommentStats
 * @description
 * @date 2025/3/27 下午6:36
 * @Version 1.0
 */
@Data
public class CommentStats {
	private Integer positiveComments;  // 好评数
	private Integer totalComments;     // 总评价数
	private Integer checkedInUsers;
}
