package com.deeplove.neighborhelp.balanceService.infrastructure.repository;

import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhelp.balanceService.infrastructure.mapper.TransactionRecordMapper;
import com.deeplove.neighborhelp.balanceService.infrastructure.mapper.UserWalletMapper;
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
