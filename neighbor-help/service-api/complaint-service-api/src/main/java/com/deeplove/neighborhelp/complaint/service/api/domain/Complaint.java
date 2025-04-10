package com.deeplove.neighborhelp.complaint.service.api.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("complaint")
public class Complaint implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 投诉ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 投诉用户ID */
    private Long userId;

    /** 被投诉邻工ID */
    private Long workerId;

    /** 关联订单ID */
    private Long orderId;

    /** 投诉描述 */
    private String description;

    /** 投诉附件1(图片URL) */
    private String attachment1;

    /** 投诉附件2 */
    private String attachment2;

    /** 投诉附件3 */
    private String attachment3;

    /** 投诉附件4 */
    private String attachment4;

    /** 投诉附件5 */
    private String attachment5;

    /** 投诉附件6 */
    private String attachment6;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
