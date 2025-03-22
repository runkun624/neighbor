package com.deeplove.neighborhlep.balanceService.domain.aggregate;

import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.domain.entity.WithdrawOrder;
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
    private Long balance;
    private Long lastWithdrawTime;

    private List<TransactionRecord> transactionRecords = new ArrayList<>();
    private List<WithdrawOrder> withdrawOrders = new ArrayList<>();

    private void increaseBalance(TransactionRecord transactionRecord) {
        this.balance += transactionRecord.getMoney();
        this.transactionRecords.add(transactionRecord);
    }

    private void decreaseBalance(TransactionRecord transactionRecord) {
        this.balance -= transactionRecord.getMoney();
        this.transactionRecords.add(transactionRecord);
    }

    public void processTransaction(TransactionRecord transactionRecord) {
        if (transactionRecord.getType().isIncome()) {
            increaseBalance(transactionRecord);
        } else {
            decreaseBalance(transactionRecord);
        }
    }
}
