package com.deeplove.neighborhlep.balanceService.interfaces.dto;

import com.deeplove.community.common.core.type.TransactionType;
import lombok.Data;

@Data
public class TransactionDto {
    private Long id;
    private Long walletId;
    private int money;
    private String description;
    private TransactionType type;
    private Long businessId;
    private Long relatedUserId;
}
