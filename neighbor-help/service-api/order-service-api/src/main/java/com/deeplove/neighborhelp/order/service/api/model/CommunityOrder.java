package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deeplove.community.common.core.type.Gender;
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
    private Long id;

    @TableField("order_sn")
    private String orderSn;

    @TableField("user_id")
    private Long userId;

    @TableField("worker_id")
    private Long workerId;

    /**
     * 1 published 已发布
     * 2 cancled 已取消
     * 3 accepted 已接单
     * 4 started 已开始服务
     * 5 ended 已结束服务
     * 6 finished 已完成
     */
    @TableField("order_status")
    private Integer orderStatus;

    private String title;

    private String description;

    @TableField("user_address")
    private String userAddress;

    @TableField("address_name")
    private String addressName;

    private String address;

    @TableField("province_code")
    private String provinceCode;

    @TableField("city_code")
    private String cityCode;

    @TableField("district_code")
    private String districtCode;

    @TableField("street_code")
    private String streetCode;

    @TableField("village_code")
    private String villageCode;

    @TableField("lat_lon")
    private String latLon;

    @TableField("prefer_gender")
    private Gender preferGender;

    @TableField("prefer_min_age")
    private Integer preferMinAge;

    @TableField("prefer_max_age")
    private Integer preferMaxAge;

    @TableField("prefer_max_dist")
    private Integer preferMaxDist;

    @TableField("prefer_min_rate")
    private Integer preferMinRate;

    @TableField("expect_start_time")
    private LocalDateTime expectStartTime;

    @TableField("expect_duration")
    private Integer expectDuration;

    private Integer price;

    private Boolean commented;

    private Boolean voluntary;

    private Boolean penalty;

    private Boolean broadcast;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField("canceled_time")
    private LocalDateTime canceledTime;

    @TableField("finished_time")
    private LocalDateTime finishedTime;

    @TableField("accepted_time")
    private LocalDateTime acceptedTime;

    private Boolean editing;
}
