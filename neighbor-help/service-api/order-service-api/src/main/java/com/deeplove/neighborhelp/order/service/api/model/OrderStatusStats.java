package com.deeplove.neighborhelp.order.service.api.model;

import lombok.Data;

// 订单状态统计，统计某用户的所以订单状态的对应数量
@Data
public class OrderStatusStats {
    private int published;

    private int canceled;

    private int accepted;

    private int started;

    private int ended;

    private int finished;
}
