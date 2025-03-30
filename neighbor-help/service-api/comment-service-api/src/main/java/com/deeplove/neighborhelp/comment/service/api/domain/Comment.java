package com.deeplove.neighborhelp.comment.service.api.domain;


import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单评价表
 */
@Data
@TableName("comment")
public class Comment implements Serializable {
    
    /** 评价ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 评价用户ID */
    @TableField("user_id")
    private Long userId;
    
    /** 被评价邻工ID */
    @TableField("worker_id")
    private Long workerId;
    
    /** 关联订单ID */
    @TableField("order_id")
    private Long orderId;
    
    /** 效率评分(1-5星) */
    @TableField("efficiency_score")
    private Integer efficiencyScore;
    
    /** 质量评分(1-5星) */
    @TableField("quality_score")
    private Integer qualityScore;
    
    /** 性价比评分(1-5星) */
    @TableField("cost_effective_score")
    private Integer costEffectiveScore;
    
    /** 评价描述 */
    @TableField("description")
    private String description;
    
    /** 评价附件1(图片URL) */
    @TableField("attachment1")
    private String attachment1;
    
    /** 评价附件2 */
    @TableField("attachment2")
    private String attachment2;
    
    /** 评价附件3 */
    @TableField("attachment3")
    private String attachment3;
    
    /** 评价附件4 */
    @TableField("attachment4")
    private String attachment4;
    
    /** 评价附件5 */
    @TableField("attachment5")
    private String attachment5;
    
    /** 评价附件6 */
    @TableField("attachment6")
    private String attachment6;
    
    /** 创建时间 */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 更新时间 */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
