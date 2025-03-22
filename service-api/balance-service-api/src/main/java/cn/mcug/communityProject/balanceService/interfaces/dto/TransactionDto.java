package cn.mcug.communityProject.balanceService.interfaces.dto;

import cn.mcug.communityProject.common.core.type.TransactionType;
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
