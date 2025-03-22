package com.deeplove.neighborhelp.balanceService.domain.service;

import com.deeplove.neighborhelp.balanceService.domain.IRepository.ITransactionRepository;
import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class WalletAndTransactionService {
    @Autowired
    private IUserWalletRepository userBalanceRepository;
    @Autowired
    private ITransactionRepository transactionRepository;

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

    public boolean saveAllBatch(List<UserWallet> userWallets) {
        transactionRepository.saveBatch(userWallets.stream().flatMap(userWallet -> userWallet.getTransactionRecords().stream()).collect(Collectors.toList()));
        userBalanceRepository.saveBatch(userWallets);
        return true;
    }
}
