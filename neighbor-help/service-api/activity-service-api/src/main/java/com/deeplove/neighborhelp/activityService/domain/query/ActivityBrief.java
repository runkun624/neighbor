package com.deeplove.neighborhelp.activityService.domain.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author 邹璞
 * @className ActivityBriefVo
 * @description
 * @date 2025/3/29 下午3:45
 * @Version 1.0
 */
@Schema(description = "活动简要VO")
@Data
public class ActivityBrief {
	@Schema(description = "活动总数")
	private int total;

	@Schema(description = "活动ID")
	@JsonFormat(shape = JsonFormat.Shape.STRING)
	private Long id;

	@Schema(description = "活动标题")
	private String title;

	@Schema(description = "活动描述")
	private String description;

	@Schema(description = "活动状态（枚举值：published/started/ended）")
	private String status;

	@Schema(description = "已报名人数")
	private Long registerAmount;

	@Schema(description = "活动开始时间")
	private String startTime;

	@Schema(description = "活动举办地点")
	private String location;

	@Schema(description = "用户报名状态（true/false）")
	private boolean signed;
}
