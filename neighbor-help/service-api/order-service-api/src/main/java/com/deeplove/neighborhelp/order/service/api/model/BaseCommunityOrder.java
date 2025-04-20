package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.*;
import com.deeplove.community.common.core.type.Gender;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * 社区订单基类
 */
@Data
public class BaseCommunityOrder {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    protected Long id;

    @NotNull(message = "标题不能为空")
    private String title;

    @TableField("order_sn")
    protected String orderSn;

    @TableField("user_id")
    protected Long userId;

    @TableField("worker_id")
    protected Long workerId;

    @TableField("order_status")
    protected Integer orderStatus;

    @NotNull(message = "描述不能为空")
    protected String description;

    @TableField("user_address")
    protected String userAddress;

    @TableField("address_name")
    protected String addressName;

    protected String address;

    @TableField("lat_lon")
    protected String latLon;

    @TableField("prefer_gender")
    protected Gender preferGender;

    @TableField("prefer_min_age")
    protected Integer preferMinAge;

    @TableField("prefer_max_age")
    protected Integer preferMaxAge;

    @TableField("prefer_max_dist")
    protected Integer preferMaxDist;

    @TableField("prefer_min_rate")
    protected Integer preferMinRate;

    @NotNull(message = "预计开始时间不能为空")
    @TableField("expect_start_time")
    protected LocalDateTime expectStartTime;

    @NotNull(message = "预计时长不能为空")
    @TableField("expect_duration")
    protected Integer expectDuration;

    protected Integer price;

    @TableField(value = "commented", jdbcType = JdbcType.TINYINT)
    protected Boolean commented;

    @TableField(value = "voluntary", jdbcType = JdbcType.TINYINT)
    protected Boolean voluntary;

    /**
     *  是否收取违约金
     */
    @TableField(value = "penalty", jdbcType = JdbcType.TINYINT)
    protected Boolean penalty;

    @TableField(value = "broadcast", jdbcType = JdbcType.TINYINT)
    protected Boolean broadcast;

    @TableField("start_time")
    protected LocalDateTime startTime;

    @TableField("end_time")
    protected LocalDateTime endTime;

    @TableField(fill = FieldFill.INSERT)
    protected LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    protected LocalDateTime updateTime;

    @TableField("canceled_time")
    protected LocalDateTime canceledTime;

    @TableField("finished_time")
    protected LocalDateTime finishedTime;

    @TableField("accepted_time")
    protected LocalDateTime acceptedTime;
}