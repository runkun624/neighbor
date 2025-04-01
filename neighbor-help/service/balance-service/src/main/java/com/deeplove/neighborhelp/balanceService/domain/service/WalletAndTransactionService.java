package com.deeplove.neighborhelp.balanceService.domain.service;

import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.domain.entity.WithdrawOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class WalletAndTransactionService {
    @Autowired
    private IUserWalletRepository userWalletRepository;

    public boolean verifyTransaction(List<TransactionRecord> transactionRecords) {
        AtomicLong income = new AtomicLong();
        AtomicLong outcome = new AtomicLong();
        // 给transactionRecords去重，以TransactionRecord的id为准，然后进行支出和收入的校验
        transactionRecords.stream()
                .collect(Collectors.groupingBy(TransactionRecord::getId))
                .forEach((id, records) -> {
                    if (records.size() > 1) {
                        throw new IllegalArgumentException("重复的交易记录");
                    }
                    TransactionRecord record = records.get(0);
                    if (record.getType().isIncome()) {
                        income.addAndGet(record.getMoney());
                    } else {
                        outcome.addAndGet(record.getMoney());
                    }
                });
        return income.get() == outcome.get();
    }

    /**
     * 从缓存中处理流水记录，
     * transactionRecord:
     * <br/>
     * - 所有支出类型都会同步到缓存
     * <br/>
     * - 收入类型的流水记录只有在synced字段为true时才会更新到缓存
     *
     * @param transactionRecords 流水记录列表
     */
    @Transactional
    public void processAndSaveBatch(List<TransactionRecord> transactionRecords) {
        List<Runnable> rollbackActions = new ArrayList<>();
        try {
            // 预增或预减缓存
            transactionRecords.forEach(tr -> {
                boolean preAction = false;
                Long walletId = tr.getWalletId();
                Long money = tr.getMoney();

                if (!tr.getType().isIncome()
                        && userWalletRepository.preDeclineWalletById(walletId, money)) {
                    // 预减缓存，并记录回滚操作（回滚预增）
                    preAction = true;
                    rollbackActions.add(() -> userWalletRepository.preIncreaseWalletById(walletId, money));
                } else if (tr.isSynced()
                        && userWalletRepository.preIncreaseWalletById(walletId, money)) {
                    // 预增缓存，并记录回滚操作（回滚预减）
                    preAction = true;
                    rollbackActions.add(() -> userWalletRepository.preDeclineWalletById(walletId, money));
                } else {
                    preAction = true;
                }

                if (!preAction) {
                    throw new IllegalArgumentException("预处理失败，钱包id: " + walletId + "，金额: " + money);
                }
            });
            // 保存流水记录到数据库
            userWalletRepository.saveBatchTransactions(transactionRecords);
        } catch (Exception e) {
            rollbackActions.forEach(Runnable::run);
            throw new RuntimeException("处理流水记录失败", e);
        }
    }
}
