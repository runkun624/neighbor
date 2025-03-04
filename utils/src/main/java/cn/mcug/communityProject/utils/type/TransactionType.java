package cn.mcug.communityProject.utils.type;

import lombok.Getter;

public enum TransactionType {
    LL_ORDER_INCOME("LL_ORDER_INCOME", true),
    LL_PENALTY_INCOME("LL_PENALTY_INCOME", true),
    WITHDRAW_COST("WITHDRAW_COST", false),
    ;
    @Getter
    private final String typeKey;
    @Getter
    private final boolean income;

    TransactionType(String typeKey, boolean income) {
        this.typeKey = typeKey;
        this.income = income;
    }
}
