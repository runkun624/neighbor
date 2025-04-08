package com.deeplove.neighborhelp.paymentService.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class OrderRequest {
    @NotBlank(message = "订单号不能为空")
    private long orderId;

    @NotBlank(message = "微信用户id不能为空")
    private String openId;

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
