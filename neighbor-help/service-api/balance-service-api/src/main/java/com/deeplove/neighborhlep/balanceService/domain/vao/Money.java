package com.deeplove.neighborhlep.balanceService.domain.vao;

import lombok.Getter;

@Getter
public class Money {
    private final int money;

    public Money(int money) {
        if (money < 0) {
            throw new IllegalArgumentException("money must be greater than 0");
        }
        this.money = money;
    }
}
