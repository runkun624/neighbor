package cn.mcug.communityProject.balanceService.domain.IRepository;

import cn.mcug.communityProject.balanceService.domain.aggregate.UserBalance;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface IBalanceQueryRepository {
    UserBalance findByUserId(Long userId);

    IPage<TransactionRecord> getTransactionRecordListByUserId(long userId, int page, int size);
}