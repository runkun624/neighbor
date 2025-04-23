package com.deeplove.neighborhelp.activityService.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动详情VO
 */
@Schema(description = "活动详情VO")
@Data
public class ActivityDetailVo {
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

    @Schema(description = "活动结束时间")
    private String endTime;

    @Schema(description = "活动举办地点")
    private String location;

    @Schema(description = "预计持续时间（单位：分钟）")
    private Integer predictDuration;

    @Schema(description = "活动封面图URL地址")
    private String picture;

    @Schema(description = "用户的身份（user/worker")
    private String userRole;

    @Schema(description = "用户参与状态（true/false）")
    private boolean joined;

    @Schema(description = "用户报名状态（true/false）")
    private boolean signed;
    @Schema(description = "用户提交建议状态（true/false）")
    private boolean submitted;
    @Schema(description = "用户点评内容，null表示未点评")
    private String comment;
}