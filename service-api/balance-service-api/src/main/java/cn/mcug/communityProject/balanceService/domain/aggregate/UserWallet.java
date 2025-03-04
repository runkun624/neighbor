package cn.mcug.communityProject.balanceService.domain.aggregate;

import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.domain.entity.WithdrawOrder;
import com.baomidou.mybatisplus.annotation.TableId;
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
public class UserWallet {
    @TableId
    private Long id;
    private Long userId;
    private long balance;
    private Long lastWithdrawTime;
    private List<TransactionRecord> transactionRecords = new ArrayList<>();
    private List<WithdrawOrder> withdrawOrders = new ArrayList<>();

    public void increaseBalance(TransactionRecord transactionRecord) {
        this.balance += transactionRecord.getMoney();
        this.transactionRecords.add(transactionRecord);
    }

    public void decreaseBalance(TransactionRecord transactionRecord) {
        this.balance -= transactionRecord.getMoney();
        this.transactionRecords.add(transactionRecord);
    }
}
