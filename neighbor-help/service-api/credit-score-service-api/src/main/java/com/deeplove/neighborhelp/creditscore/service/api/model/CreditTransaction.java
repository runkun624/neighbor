package com.deeplove.neighborhelp.creditscore.service.api.model;

import com.baomidou.mybatisplus.annotation.*;
import com.deeplove.neighborhelp.creditscore.service.api.enmu.ChangeType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("credit_transaction")
@Builder
public class CreditTransaction {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id; // 主键ID

    @TableField("worker_id")
    private Long workerId; // 邻工ID

    @TableField("order_id")
    private Long orderId; // 关联订单ID

    @TableField("change_type")
    private ChangeType changeType; // 使用 Java 枚举映射 MySQL ENUM

    @TableField("change_value")
    private Integer changeValue; // 变动数值（正数加分，负数减分）

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime; // 创建时间

}
