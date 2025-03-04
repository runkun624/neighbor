package cn.mcug.communityProject.balanceService.domain.IRepository;

import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;

import java.util.List;

public interface IUserWalletRepository {
    List<UserWallet> findByUserId(Long userId);

    void save(UserWallet balance);  // 需实现乐观锁版本递增

    void saveTransaction(TransactionRecord transaction);

    void saveTransactions(List<TransactionRecord> transactions);

    boolean updateAll(UserWallet userWallet);

    List<TransactionRecord> findBalanceDetailsByUserId(Long loginId);
}
