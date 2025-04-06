package com.deeplove.neighborhelp.commentservice.domain;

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
 * @Author wangxinran1
 * @Date 2025/4/2 20:22
 **/
@Data
@TableName("user_comment_score")
public class UserCommentScore implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 计算的评论数
     */
    private Integer count;

    /**
     * 最终效率评分(1.00-5.00)
     */
    private BigDecimal finalEfficiencyScore;

    /**
     * 最终质量评分(1.00-5.00)
     */
    private BigDecimal finalQuantityScore;

    /**
     * 最终性价比评分(1.00-5.00)
     */
    private BigDecimal finalCostEffectiveScore;

    /**
     * 最终评分(1.00-5.00)
     */
    private BigDecimal finalScore;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}