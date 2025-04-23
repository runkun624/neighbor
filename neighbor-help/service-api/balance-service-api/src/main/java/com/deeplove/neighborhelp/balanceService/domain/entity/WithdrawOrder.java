package com.deeplove.neighborhelp.balanceService.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.deeplove.community.common.core.type.BatchStatus;
import com.deeplove.community.common.core.type.WithdrawPlatform;
import com.deeplove.neighborhelp.balanceService.domain.vao.BatchId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "user_wallet_withdraw")
public class WithdrawOrder {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;        // 提现ID（主键）
    private Long walletId;             // 用户ID
    private Long money;               // 提现金额（分）
    private String description;      // 提现描述

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date withdrawTime;    // 提现时间
    private WithdrawPlatform platform;         // 提现平台
    private boolean initiate;         // 是否已发起提现（true: 发起提现，false: 还未发起）
    private BatchId batchId;          // SDK批次号
    private BatchStatus status;      // 转账状态（如 PENDING/SUCCESS/FAILED）

    public static WithdrawOrder userWithdraw(Long walletId, Long money) {
        if (walletId == null || money == null || money <= 0) {
            throw new IllegalArgumentException("walletId or money is null");
        }
        return WithdrawOrder.builder()
                .id(IdUtils.snowflakeId())
                .walletId(walletId)
                .money(money)
                .description("用户提现")
                .withdrawTime(new Date())
                .platform(WithdrawPlatform.WX_PAY)
                .initiate(false)
                .batchId(null)
                .status(BatchStatus.PENDING)
                .build();
    }
}
