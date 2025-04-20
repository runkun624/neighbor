package com.deeplove.neighborhelp.activityService.domain.vo;

import com.deeplove.neighborhelp.activityService.domain.query.ReportItem;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author 邹璞
 * @className ActivityReportVO
 * @description
 * @date 2025/3/25 下午9:42
 * @Version 1.0
 */
@Schema(description = "")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActivityReportVo {
	@Schema(description = "活动id")
	@JsonFormat(shape = JsonFormat.Shape.STRING)
	private Long activityId;

	@Schema(description = "活动标题")
	private String title;

	@Schema(description = "活动描述")
	private String description;

	@Schema(description = "活动开始时间")
	private String startTime;

	@Schema(description = "活动结束时间")
	private String endTime;

	@Schema(description = "活动举办地点")
	private String location;

	@Schema(description = "活动封面图URL地址")
	private String picture;

	@Schema(description = "活动实际用时")
	private Integer usedTime;

	@Schema(description = "活动报名人数")
	private Integer sigApplicants;

	@Schema(description = "报名社工数量")
	private Integer sigWorkers;

	@Schema(description = "报名爱心企业数量")
	private Integer sigEnterprises;

	@Schema(description = "签到（参加）人员数量")
	private Integer attApplicants;

	@Schema(description = "签到（参加）社工数量")
	private Integer attWorkers;

	@Schema(description = "签到（参加）爱心企业数量")
	private Integer attEnterprises;

	@Schema(description = "好评率")
	private Double positiveRating;

	@Schema(description = "参与率")
	private Double participationRate;

	@Schema(description = "活动详情类型简报的数量")
	private Integer activityDetailCount;

	@Schema(description = "积极分子风采简报的数量")
	private Integer activityActivistCount;

	@Schema(description = "简报list")
	private List<ReportItem> reportItems;
}
