package cn.mcug.communityProject.balanceService.domain.IRepository;

import cn.mcug.communityProject.balanceService.domain.aggregate.UserBalance;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;

import java.util.List;

public interface IUserBalanceRepository {
    UserBalance findByUserId(Long userId);

    void save(UserBalance balance);  // 需实现乐观锁版本递增

    void saveTransaction(TransactionRecord transaction);

    void saveTransactions(List<TransactionRecord> transactions);
}
