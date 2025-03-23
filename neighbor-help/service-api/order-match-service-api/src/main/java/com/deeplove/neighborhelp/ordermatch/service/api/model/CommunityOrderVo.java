package com.deeplove.neighborhelp.ordermatch.service.api.model;

import cn.mcug.communityProject.order.service.api.model.CommunityOrder;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单匹配接口输出的对象
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommunityOrderVo {
    private Long orderId;
    private String userName;
    // TODO 枚举
    private String orderTag;
    private Double orderPrice;
    private Integer orderStatus;
    private String orderAddress;

    public CommunityOrderVo(CommunityOrder communityOrder, String userName) {
        this.orderId = communityOrder.getId();
        this.userName = userName;
        // TODO
        this.orderTag = communityOrder.getDescription();
        this.orderPrice = communityOrder.getPrice();
        this.orderStatus = communityOrder.getOrderStatus();
        this.orderAddress = communityOrder.getAddress();
    }
}
