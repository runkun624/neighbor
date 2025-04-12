package com.deeplove.neighborhelp.collectionService.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("star")
public class Collection {
    @TableId(type = IdType.ASSIGN_ID) // 雪花ID
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("worker_id")
    private Long workerId;

    @TableField(value = "create_time", fill = FieldFill.INSERT) // 插入时自动填充
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE) // 插入和更新时自动填充
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}