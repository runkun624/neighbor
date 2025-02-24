package cn.mcug.communityProject.balanceService.domain.aggregate;

import cn.mcug.communityProject.balanceService.domain.vao.BatchId;
import cn.mcug.communityProject.balanceService.pojo.type.BatchStatus;
import cn.mcug.communityProject.balanceService.pojo.type.WithdrawPlatform;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WithdrawOrder {
    private long withdrawId;        // 提现ID（主键）
    private long userId;             // 用户ID
    private int money;               // 提现金额（分）
    private String description;      // 提现描述
    private long withdrawTime;    // 提现时间
    private WithdrawPlatform platform;         // 提现平台
    private BatchId batchId;          // SDK批次号
    private BatchStatus status;      // 转账状态（如 PENDING/SUCCESS/FAILED）

    public WithdrawOrder(long userId, int money, String description, WithdrawPlatform platform) {
        this.withdrawId = 12345/*雪花生成*/;
        this.userId = userId;
        this.money = money;
        this.description = description;
        this.withdrawTime = Instant.now().getEpochSecond();
        this.platform = platform;
        this.batchId = null;
        this.status = null;
    }
}
