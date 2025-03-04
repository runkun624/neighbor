package cn.mcug.communityProject.balanceService.interfaces.dto;

import cn.mcug.communityProject.utils.type.TransactionType;
import lombok.Data;

@Data
public class TransactionDto {
    private Long userId;
    private int money;
    private String dealingDescription;
    private TransactionType type;
    private Long orderId;
    private Long fromUserId;
    private Long happenedTime;
}
