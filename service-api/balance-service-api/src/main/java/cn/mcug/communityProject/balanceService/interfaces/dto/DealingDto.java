package cn.mcug.communityProject.balanceService.interfaces.dto;

import lombok.Data;

@Data
public class DealingDto {
    private Long userId;
    private int money;
    private String dealingDescription;
    private Long orderId;
    private Long fromUserId;
    private Long happenedTime;
}
