package cn.mcug.communityProject.balanceService.domain.entity;

import cn.mcug.communityProject.balanceService.pojo.type.IncomeType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransactionRecord {
    private long dealingId; // 变动记录id
    private long userId; // 用户id
    private int money; // 变动金额
    private IncomeType type; // 变动类型
    private String dealingDescription; // 变动描述

    private long fromUserId; // 变动来源用户id
    private long orderId; // 变动来源订单id

    private long happenedTime; // 变动时间
}
