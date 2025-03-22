package com.deeplove.neighborhelp.balanceService.domain.IRepository;

import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;

import java.util.List;

public interface IUserWalletRepository {
    List<UserWallet> findWalletsByUserId(Long userId);

    UserWallet findWalletById(Long id);

    void save(UserWallet balance);  // 需实现乐观锁版本递增

    void saveTransactions(List<TransactionRecord> transactions);

    boolean saveBatch(List<UserWallet> userWallets);
}
