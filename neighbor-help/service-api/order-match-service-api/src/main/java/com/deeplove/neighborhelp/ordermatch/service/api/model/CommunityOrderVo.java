package com.deeplove.neighborhelp.ordermatch.service.api.model;

import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 订单匹配接口输出的对象
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommunityOrderVo {
    private Long orderId;
    // 用户姓名
    private String userName;
    private List<String> orderTag;
    private Integer orderPrice;
    private String orderAddress;
    private Integer orderStatus;

    public CommunityOrderVo(OrderDetail orderDetail) {
        this.orderId = orderDetail.getId();
        this.userName = orderDetail.getUserName();
        this.orderTag = orderDetail.getTagName();
        this.orderPrice = orderDetail.getPrice();
        this.orderStatus = orderDetail.getOrderStatus();
        this.orderAddress = orderDetail.getUserAddress();
    }
}
