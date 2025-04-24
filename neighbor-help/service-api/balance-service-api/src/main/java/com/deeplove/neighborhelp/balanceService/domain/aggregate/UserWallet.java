package com.deeplove.neighborhelp.balanceService.domain.aggregate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deeplove.neighborhelp.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhelp.balanceService.domain.entity.WithdrawOrder;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@TableName(value = "user_wallet")
public class UserWallet {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long userId;
    private Long balance;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastWithdrawTime;

    @TableField(exist = false)
    private List<TransactionRecord> transactionRecords = new ArrayList<>();
    @TableField(exist = false)
    private List<WithdrawOrder> withdrawOrders = new ArrayList<>();

    /**
     * 增加余额
     */
    private void increaseBalance(TransactionRecord transactionRecord) {
        this.balance += transactionRecord.getMoney();
        this.transactionRecords.add(transactionRecord);
    }

    /**
     * 减少余额
     */
    private void decreaseBalance(TransactionRecord transactionRecord) {
        this.balance -= transactionRecord.getMoney();
        /* 扣钱操作强制同步 */
        transactionRecord.setSynced(true);
        this.transactionRecords.add(transactionRecord);
    }

    /**
     * 处理交易
     */
    public void processTransaction(TransactionRecord transactionRecord) {
        if (transactionRecord.getType().isIncome()) {
            increaseBalance(transactionRecord);
        } else {
            decreaseBalance(transactionRecord);
        }
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public HashMap<String, Object> toHashMap() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("userId", userId);
        map.put("balance", balance);
        map.put("lastWithdrawTime", lastWithdrawTime);
        return map;
    }
}
