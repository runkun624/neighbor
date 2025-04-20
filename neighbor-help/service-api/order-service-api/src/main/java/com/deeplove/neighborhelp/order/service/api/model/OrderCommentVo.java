package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author wangxinran1
 * @Date 2025/4/18 21:03
 **/
@Data
@Builder
public class OrderCommentVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long workerId;
    private String workerName;
    /**
     * 邻工头像
     */
    private String avatar;
    private Boolean comment;
    private Integer orderStatus;
    /**
     * 评价内容
     */
    private String commentDetail;


    /** 效率评分(1-5星) */
    private Integer efficiencyScore;

    /** 质量评分(1-5星) */
    private Integer qualityScore;

    /** 性价比评分(1-5星) */
    private Integer costEffectiveScore;

    private String geoHash;
    /**
     * 邻工标签列表
     */
    private List<String> tagNames;

    private LocalDateTime createTime;
}
