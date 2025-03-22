package com.deeplove.neighborhlep.balanceService.domain.entity;

import com.deeplove.neighborhlep.balanceService.domain.vao.BatchId;
import com.deeplove.community.common.core.type.BatchStatus;
import com.deeplove.community.common.core.type.WithdrawPlatform;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WithdrawOrder {
    private Long id;        // 提现ID（主键）
    private Long walletId;             // 用户ID
    private int money;               // 提现金额（分）
    private String description;      // 提现描述
    private Long withdrawTime;    // 提现时间
    private WithdrawPlatform platform;         // 提现平台
    private BatchId batchId;          // SDK批次号
    private BatchStatus status;      // 转账状态（如 PENDING/SUCCESS/FAILED）

    public WithdrawOrder(Long walletId, int money, String description, WithdrawPlatform platform) {
        this.id = 12345L/*雪花生成*/;
        this.walletId = walletId;
        this.money = money;
        this.description = description;
        this.withdrawTime = Instant.now().getEpochSecond();
        this.platform = platform;
        this.batchId = null;
        this.status = null;
    }
}
