package cn.mcug.communityProject.balanceService.domain.aggregate;

import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.domain.vao.OrderId;
import cn.mcug.communityProject.balanceService.pojo.type.IncomeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserBalance {
    private long userId;
    private int balance;
    private long lastWithdrawTime;
    private List<TransactionRecord> pendingRecords = new ArrayList<>();

    public void increaseBalance(int amount, String description, OrderId orderId, long fromUserId) {
        this.balance += amount;
        pendingRecords.add(
                TransactionRecord.builder()
                        .userId(userId)
                        .money(amount)
                        .dealingDescription(description)
                        .type(IncomeType.INCOME)
                        .orderId(orderId.getOrderId())
                        .fromUserId(fromUserId)
                        .happenedTime(System.currentTimeMillis())
                        .build()
        );
    }

    public void declineBalance(int amount, String description, OrderId orderId, long fromUserId) {
        if (balance < amount) {
            throw new RuntimeException("余额不足");
        }
        this.balance -= amount;
        pendingRecords.add(
                TransactionRecord.builder()
                        .userId(userId)
                        .money(amount)
                        .dealingDescription(description)
                        .type(IncomeType.COST)
                        .orderId(orderId.getOrderId())
                        .fromUserId(fromUserId)
                        .happenedTime(System.currentTimeMillis()).build()
        );
    }
}
