package com.deeplove.neighborhelp.paymentService.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PrepareBean {
    @NotBlank(message = "订单号不能为空")
    private String orderId;

    @NotBlank(message = "用户id为空")
    private String userId;

    private int type;

    /**
     * 订单开始时间
     */
    private LocalDateTime time_start;
    /**
     * 订单结束时间
     */
    private LocalDateTime time_expire;
}
