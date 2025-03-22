package cn.mcug.communityProject.balanceService.infrastructure.repository;

import cn.mcug.communityProject.balanceService.domain.IRepository.IUserWalletRepository;
import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.infrastructure.mapper.TransactionRecordMapper;
import cn.mcug.communityProject.balanceService.infrastructure.mapper.UserWalletMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserWalletRepository implements IUserWalletRepository {

    @Autowired
    private UserWalletMapper userWalletMapper;
    @Autowired
    private TransactionRecordMapper transactionRecordMapper;


    @Override
    public List<UserWallet> findWalletsByUserId(Long userId) {
        return null;
    }

    @Override
    public UserWallet findWalletById(Long id) {
        return null;
    }

    @Override
    public void save(UserWallet balance) {

    }

    @Override
    public void saveTransactions(List<TransactionRecord> transactions) {

    }

    @Override
    public boolean saveBatch(List<UserWallet> userWallets) {
        return false;
    }
}
