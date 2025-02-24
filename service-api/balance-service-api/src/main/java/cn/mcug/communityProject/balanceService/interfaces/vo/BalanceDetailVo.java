package cn.mcug.communityProject.balanceService.interfaces.vo;

import cn.mcug.communityProject.utils.type.IncomeType;
import lombok.Data;

import java.sql.Timestamp;

@Data
public class BalanceDetailVo {
    private long dealingId;
    private int money;
    private String dealingDescription;
    private long orderId;
    private long fromUserId;
    private long happenedTime;
    private IncomeType type;

    public Timestamp getHappenedTimestamp() {
        return new Timestamp(happenedTime);
    }
}
