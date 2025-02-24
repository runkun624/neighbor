package cn.mcug.communityProject.balanceService.interfaces.vo;

import lombok.Data;

@Data
public class BalanceVo {
    private long balance;
    private long lastWithdrawTime;
}
