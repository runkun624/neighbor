package com.deeplove.community.common.core.type;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum TransactionType {
    LL_ORDER_INCOME("LL_ORDER_INCOME", true, "订单收入"),
    LL_ORDER_COST("LL_ORDER_COST", false, "订单支出"),
    LL_PENALTY_INCOME("LL_PENALTY_INCOME", true, "罚金收入"),
    LL_PENALTY_COST("LL_PENALTY_COST", false, "罚金支出"),
    WITHDRAW_COST("WITHDRAW_COST", false, "提现支出"),
    CHARGE_INCOME("CHARGE_INCOME", true, "充值收入");

    @EnumValue
    private final String typeKey;
    private final boolean income;
    private final String description;

    TransactionType(String typeKey, boolean income, String description) {
        this.typeKey = typeKey;
        this.income = income;
        this.description = description;
    }
}
