package com.deeplove.neighborhelp.recommendService.domain.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户收藏邻工表实体类
 */
@Entity
@Data
@Table(name = "recommendation",
        indexes = {
                @Index(name = "idx_user_id", columnList = "user_id"),
                @Index(name = "idx_worker_id", columnList = "worker_id"),
                @Index(name = "idx_update_time", columnList = "update_time")
        })
public class Recommend {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(generator = "snowflake-id")
    @Column(name = "id", nullable = false, columnDefinition = "BIGINT COMMENT '主键ID'")
    private Long id;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false, columnDefinition = "BIGINT COMMENT '用户ID'")
    private Long userId;

    /**
     * 邻工ID
     */
    @Column(name = "worker_id", nullable = false, columnDefinition = "BIGINT COMMENT '邻工ID'")
    private Long workerId;

    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Column(name = "update_time", nullable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'")
    private LocalDateTime updateTime;
}
