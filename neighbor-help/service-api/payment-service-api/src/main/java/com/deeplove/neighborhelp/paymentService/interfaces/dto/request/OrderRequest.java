package com.deeplove.neighborhelp.paymentService.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderRequest {
    private long orderId;

    /**
     * 微信code，需要后端根据小程序id和secret以及code获取微信的openid
     */
    @NotBlank(message = "微信code不能为空")
    private String code;

    @NotBlank(message = "商品名称不能为空")
    private String goodsName;

//    @NotBlank(message = "用户id为空")
//    private String userId;

//    private int type;

    /**
     * 订单开始时间
     */
//    private LocalDateTime time_start;
    /**
     * 订单结束时间
     */
//    private LocalDateTime time_expire;
}
