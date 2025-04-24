package com.deeplove.neighborhelp.balanceService.interfaces.dto;

import com.deeplove.community.common.core.type.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDto {
    private Long id;
    private Long walletId;
    private int money;
    private String description;
    private TransactionType type;
    private Long businessId;
    private Long relatedUserId;
}
