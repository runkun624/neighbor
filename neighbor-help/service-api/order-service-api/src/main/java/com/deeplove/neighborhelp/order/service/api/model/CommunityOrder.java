package com.deeplove.neighborhelp.order.service.api.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通用订单详情类
 *
 * @Author wangxinran1
 * @Date 2025/3/22 20:30
 **/
@Data
public class CommunityOrder {
    private Long id;
    private String orderSn;
    private Long userId;
    private Long workerId;
    private Integer orderStatus;
    private String description;
    private String userAddress;
    private String addressName;
    private String address;
    private String provinceCode;
    private String cityCode;
    private String districtCode;
    private String street;
    private String latLon;
    private PreferGender preferGender;
    private Integer preferMinAge;
    private Integer preferMaxAge;
    private Integer preferMaxDist;
    private Integer preferMinRate;
    private LocalDateTime expectStartTime;
    private Integer expectDuration;
    private Double price;
    private Integer commented;
    private Integer voluntary;
    private Integer penalty;
    private Integer broadcast;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime upLocalDateTime ;
    private LocalDateTime canceledTime;
    private LocalDateTime finishedTime;
    private LocalDateTime acceptedTime;
    private Integer editing;

    public enum PreferGender {
        male, female, none
    }
}
