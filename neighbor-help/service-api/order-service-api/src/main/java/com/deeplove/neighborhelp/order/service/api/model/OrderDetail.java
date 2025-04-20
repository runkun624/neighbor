package com.deeplove.neighborhelp.order.service.api.model;

import com.deeplove.community.common.core.type.Gender;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * redis缓存订单对象信息
 *
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetail {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String orderSn;
    private Integer orderStatus;
    private String orderAddress;
    private String title;
    private String description;
    private Gender preferGender;
    private Integer preferMinAge;
    private Integer preferMaxAge;
    private Integer preferMinRate;
    private LocalDateTime expectStartTime;
    private Integer expectDuration;
    private Integer price;
    private List<String> tags;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String userName;
    private String userAddress;
    private String userAvatar;
    private Boolean broadcast;
    private Boolean comment;
    private Boolean voluntary;
    private LocalDateTime startTime;
    private LocalDateTime acceptedTime;
    private String geoHash;
    /**
     * 是否收取违约金
     */
    private Boolean penalty;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long workerId;
    private LocalDateTime createTime;
    private List<String> workerIdList;

    /**
     * 组合orderdetail输出
     */
    public OrderDetail(BaseCommunityOrder communityOrder, UserProfileVo user, List<String> tagNameList) {
        this.id = communityOrder.getId();
        this.orderSn = communityOrder.getOrderSn();
        this.userId = user.getUserId();
        this.userName = user.getRealName();
        this.userAddress = user.getAddresses() != null ? user.getAddresses().getUserAddress() : null;
        this.userAvatar = user.getAvatar();
        this.orderAddress = communityOrder.getAddress();
        this.tags = tagNameList;
        this.price = communityOrder.getPrice();
        this.orderStatus = communityOrder.getOrderStatus();
        this.description = communityOrder.getDescription();
        this.title = communityOrder.getTitle();
        this.preferGender = communityOrder.getPreferGender();
        this.preferMinAge = communityOrder.getPreferMinAge();
        this.preferMaxAge = communityOrder.getPreferMaxAge();
        this.preferMinRate = communityOrder.getPreferMinRate();
        this.expectDuration = communityOrder.getExpectDuration();
        this.expectStartTime = communityOrder.getExpectStartTime();
        this.startTime = communityOrder.getStartTime();
        this.broadcast = communityOrder.getBroadcast();
        this.comment = communityOrder.getCommented();
        this.acceptedTime = communityOrder.getAcceptedTime();
        this.penalty = communityOrder.getPenalty();
        this.workerId = communityOrder.getWorkerId();
        this.createTime = communityOrder.getCreateTime();
        this.geoHash = communityOrder.getLatLon();
        this.voluntary = communityOrder.getVoluntary();
    }
}
