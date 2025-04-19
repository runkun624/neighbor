package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.*;
import com.deeplove.community.common.core.type.Gender;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通用订单详情类
 *
 **/
@Data
@TableName("`order`") // 注意原表名为 SQL 关键字需要反引号
public class CommunityOrder {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    protected Long id;

    @TableField("order_sn")
    protected String orderSn;

    @TableField("user_id")
    protected Long userId;

    @TableField("worker_id")
    protected Long workerId;

    /**
     * 1 published 已发布
     * 2 cancled 已取消
     * 3 accepted 已接单
     * 4 started 已开始服务
     * 5 ended 已结束服务
     * 6 finished 已完成
     */
    @TableField("order_status")
    protected Integer orderStatus;

    @NotNull(message = "标题不能为空")
    protected String title;

    @NotNull(message = "描述不能为空")
    protected String description;

    @TableField("user_address")
    protected String userAddress;

    @TableField("address_name")
    protected String addressName;

    protected String address;

    @TableField("province_code")
    protected String provinceCode;

    @TableField("city_code")
    protected String cityCode;

    @TableField("district_code")
    protected String districtCode;

    @TableField("street_code")
    protected String streetCode;

    @TableField("village_code")
    protected String villageCode;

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

    @TableField("expect_start_time")
    @NotNull(message = "预计开始时间不能为空")
    protected LocalDateTime expectStartTime;

    @TableField("expect_duration")
    @NotNull(message = "预计时长不能为空")
    protected Integer expectDuration;

    protected Integer price;

    protected Boolean commented;

    protected Boolean voluntary;

    protected Boolean penalty;

    protected Boolean broadcast;

    @TableField("start_time")
    protected LocalDateTime startTime;

    @TableField("end_time")
//    @JsonFormat(pattern = "yyyy-MM-ddTHH:mm:ss")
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

    protected Boolean editing;
}
