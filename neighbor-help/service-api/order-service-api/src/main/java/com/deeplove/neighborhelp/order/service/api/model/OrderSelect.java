package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author wangxinran1
 * @Date 2025/3/26 20:18
 **/
@Data
@TableName("order_select")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSelect {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 关联邻工ID
     */
    @TableField("worker_id")
    private Long workerId;

    /**
     * 接受状态(1-接受,0-拒绝,null-未响应)
     */
    private Integer accepted;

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
