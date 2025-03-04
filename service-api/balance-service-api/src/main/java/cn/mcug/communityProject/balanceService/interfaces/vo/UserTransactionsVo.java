package cn.mcug.communityProject.balanceService.interfaces.vo;

import cn.mcug.communityProject.utils.type.TransactionType;
import lombok.Data;

import java.sql.Timestamp;

@Data
public class UserTransactionsVo {
    private Long dealingId;
    private long money;
    private String dealingDescription;
    private Long orderId;
    private Long fromUserId;
    private Long happenedTime;
    private TransactionType type;

    public Timestamp getHappenedTimestamp() {
        return new Timestamp(happenedTime);
    }
}
