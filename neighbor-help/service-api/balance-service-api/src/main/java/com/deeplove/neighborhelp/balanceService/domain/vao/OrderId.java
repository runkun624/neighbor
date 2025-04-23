package com.deeplove.neighborhelp.balanceService.domain.vao;

import lombok.Getter;

@Getter
public class OrderId {
    private final long orderId;

    public OrderId(long orderNo) {
        this.orderId = orderNo;
    }
}
