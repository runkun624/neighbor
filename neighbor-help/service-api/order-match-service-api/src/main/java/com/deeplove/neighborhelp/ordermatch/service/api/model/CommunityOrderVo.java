package com.deeplove.neighborhelp.ordermatch.service.api.model;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 订单匹配接口输出的对象
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommunityOrderVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;
    // 用户姓名
    private String userName;
    private String userAvatar;
    private List<String> orderTag;
    private Integer orderPrice;
    private String orderAddress;
    private Integer orderStatus;
    private Double[] distance;
}
