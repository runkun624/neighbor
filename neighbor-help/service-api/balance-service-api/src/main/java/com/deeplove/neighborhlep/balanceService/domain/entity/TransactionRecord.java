package com.deeplove.neighborhlep.balanceService.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.ChargeDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.deeplove.community.common.core.type.TransactionType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = false) /* 目前设置为false，即比较对象时不会比较父类的内容 */
@Data
@Builder
@TableName(value = "user_wallet_transaction")
public class TransactionRecord {
    @TableId
    private Long id; // 变动记录id
    private Long walletId; // 用户id
    private long money; // 变动金额
    private TransactionType type; // 变动类型
    private String description; // 变动描述

    private Long relatedUserId; // 变动来源用户id
    private Long orderId; // 变动来源订单id

    /**
     * 收入流水中，income类型(除了充值)的不实时同步到balance中，每日跑批进行同步
     */
    private boolean synced; // 是否已同步到余额
    private Long syncTime; // 同步时间

    public static List<TransactionRecord> from(List<TransactionDto> transactionDtos) {
        return transactionDtos.stream().map(transactionDto -> {
            String description = transactionDto.getDescription() == null
                    ? transactionDto.getType().getDescription()
                    : transactionDto.getDescription();
            Long id = transactionDto.getId() == null
                    ? IdUtils.snowflakeId()
                    : transactionDto.getId();
            return TransactionRecord.builder()
                    .id(id)
                    .walletId(transactionDto.getWalletId())
                    .money(transactionDto.getMoney())
                    .type(transactionDto.getType())
                    .description(description)
                    .relatedUserId(transactionDto.getRelatedUserId())
                    .orderId(transactionDto.getBusinessId())
                    .synced(false)
                    .build();
        }).toList();
    }

    /*
     * 此处或许可以使用baseEntity的时间？
     * private Long happenedTime; // 变动时间
     * */
}
