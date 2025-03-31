package com.deeplove.neighborhelp.order.service.api.model;

import com.deeplove.community.common.core.type.Gender;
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
    private Long id;
    private String orderSn;
    private Integer orderStatus;
    private String description;
    private String userAddress;
    private Gender preferGender;
    private Integer preferMinAge;
    private Integer preferMaxAge;
    private Integer preferMinRate;
    private LocalDateTime expectStartTime;
    private Integer expectDuration;
    private Integer price;
    private List<String> tagName;
    private String userName;
    private Boolean broadcast;

    /**
     * 组合orderdetail输出
     */
    public OrderDetail(CommunityOrder communityOrder, String userName, List<String> tagNameList) {
        this.id = communityOrder.getId();
        this.orderSn = communityOrder.getOrderSn();
        this.userName = userName;
        this.tagName = tagNameList;
        this.price = communityOrder.getPrice();
        this.orderStatus = communityOrder.getOrderStatus();
        this.userAddress = communityOrder.getAddress();
        this.description = communityOrder.getDescription();
        this.preferGender = communityOrder.getPreferGender();
        this.preferMinAge = communityOrder.getPreferMinAge();
        this.preferMaxAge = communityOrder.getPreferMaxAge();
        this.preferMinRate = communityOrder.getPreferMinRate();
        this.expectDuration = communityOrder.getExpectDuration();
        this.expectStartTime = communityOrder.getExpectStartTime();
        this.broadcast = communityOrder.getBroadcast();
    }
}
