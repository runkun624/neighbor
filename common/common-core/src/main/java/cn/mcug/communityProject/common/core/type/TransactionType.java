package cn.mcug.communityProject.common.core.type;

import lombok.Getter;

@Getter
public enum TransactionType {
    LL_ORDER_INCOME("LL_ORDER_INCOME", true, "订单收入"),
    LL_PENALTY_INCOME("LL_PENALTY_INCOME", true, "罚金收入"),
    WITHDRAW_COST("WITHDRAW_COST", false, "提现支出"),
    ;
    private final String typeKey;
    private final boolean income;
    private final String description;

    TransactionType(String typeKey, boolean income, String description) {
        this.typeKey = typeKey;
        this.income = income;
        this.description = description;
    }
}
