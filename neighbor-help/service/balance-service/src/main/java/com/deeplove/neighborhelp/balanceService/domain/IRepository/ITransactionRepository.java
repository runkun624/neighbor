package com.deeplove.neighborhelp.balanceService.domain.IRepository;

import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;

import java.util.List;

public interface ITransactionRepository {
    void saveBatch(List<TransactionRecord> collect);

    List<TransactionRecord> findByUserIdAndWalletId(Long walletId);
}
