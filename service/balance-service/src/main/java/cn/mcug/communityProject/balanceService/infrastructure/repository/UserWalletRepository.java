package cn.mcug.communityProject.balanceService.infrastructure.repository;

import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.infrastructure.mapper.TransactionRecordMapper;
import cn.mcug.communityProject.balanceService.infrastructure.mapper.UserWalletMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserWalletRepository implements UserWalletRepository {

    @Autowired
    private UserWalletMapper userWalletMapper;
    @Autowired
    private TransactionRecordMapper transactionRecordMapper;

    @Override
    public List<UserWallet> findByUserId(Long userId) {
        return userWalletMapper.selectList(Wrappers.<UserWallet>lambdaQuery()
                .eq(UserWallet::getUserId, userId));
    }

    @Override
    public void save(UserWallet balance) {

    }

    @Override
    public void saveTransaction(TransactionRecord transaction) {

    }

    @Override
    public void saveTransactions(List<TransactionRecord> transactions) {

    }

    @Override
    public boolean updateAll(UserWallet userWallet) {
        if (!userWalletMapper.exists(Wrappers.<UserWallet>lambdaQuery()
                .eq(UserWallet::getId, userWallet.getId()))) {
            return false;
        }
        transactionRecordMapper.insert(userWallet.getTransactionRecords());
        return userWalletMapper.updateById(userWallet) == 1;
    }

    @Override
    public List<TransactionRecord> findBalanceDetailsByUserId(Long loginId) {

    }
}
