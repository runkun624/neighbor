package cn.mcug.communityProject.balanceService.domain.IRepository;

import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;

import java.util.List;

public interface ITransactionRepository {
    void saveBatch(List<TransactionRecord> collect);

    List<TransactionRecord> findByUserIdAndWalletId(Long walletId);
}
