package cn.mcug.communityProject.balanceService.interfaces.dto;

import lombok.Data;

@Data
public class DealingDto {
    private long userId;
    private int money;
    private String dealingDescription;
    private long orderId;
    private long fromUserId;
    private long happenedTime;
}
