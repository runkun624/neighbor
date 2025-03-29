package com.deeplove.neighborhelp.creditscore.service.api.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 邻工信誉积分表
 */
@Data
@TableName("credit")
public class Credit {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id; // 主键ID

    @TableField("worker_id")
    private Long workerId; // 邻工ID

    @TableField("score")
    private Integer score; // 信誉积分

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime; // 创建时间

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime; // 更新时间
}
