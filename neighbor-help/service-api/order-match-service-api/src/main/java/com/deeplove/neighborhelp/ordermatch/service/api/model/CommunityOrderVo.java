package com.deeplove.neighborhelp.ordermatch.service.api.model;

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
    private String age;
    private String sex;
    private Double score;
}
