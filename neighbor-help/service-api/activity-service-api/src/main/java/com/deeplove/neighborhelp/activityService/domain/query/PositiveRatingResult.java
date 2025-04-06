package com.deeplove.neighborhelp.activityService.domain.query;

import lombok.Data;

/**
 * @author 邹璞
 * @className RatingResult
 * @description
 * @date 2025/3/27 上午1:29
 * @Version 1.0
 */
@Data
public class PositiveRatingResult {
	private Long positiveCount;
	private Long totalCount;
	private Double positiveRating;
}
