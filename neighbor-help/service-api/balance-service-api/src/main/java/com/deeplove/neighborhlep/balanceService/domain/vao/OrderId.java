package com.deeplove.neighborhlep.balanceService.domain.vao;

import lombok.Data;
import lombok.Getter;

@Getter
public class OrderId {
    private final long orderId;

    public OrderId(long orderNo) {
        this.orderId = orderNo;
    }
}
