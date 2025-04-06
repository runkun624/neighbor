package com.deeplove.neighborhelp.comment.service.api.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户历史评分表
 */
@Data
@TableName("user_comment_score")
public class UserCommentScore implements Serializable {

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    /** 计算的评论数 */
    @TableField("count")
    private Integer count;

    /** 最终效率评分(1.00-5.00) */
    @TableField("final_efficiency_score")
    private BigDecimal finalEfficiencyScore;

    /** 最终质量评分(1.00-5.00) */
    @TableField("final_quantity_score")
    private BigDecimal finalQuantityScore;

    /** 最终性价比评分(1.00-5.00) */
    @TableField("final_cost_effective_score")
    private BigDecimal finalCostEffectiveScore;

    /** 最终评分(1.00-5.00) */
    @TableField("final_score")
    private BigDecimal finalScore;

    /** 创建时间 */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
