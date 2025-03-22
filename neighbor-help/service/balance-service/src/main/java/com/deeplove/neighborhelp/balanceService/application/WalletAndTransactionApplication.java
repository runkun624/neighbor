package com.deeplove.neighborhelp.balanceService.application;

import com.deeplove.neighborhelp.balanceService.domain.IRepository.ITransactionRepository;
import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WalletAndTransactionApplication {
    @Autowired
    private IUserWalletRepository userWalletRepository;
    @Autowired
    private ITransactionRepository transactionRepository;

    public List<UserWallet> getUserBalance(Long loginId) {
        List<UserWallet> userWallets = userWalletRepository.findWalletsByUserId(loginId);
        return userWallets;
    }

    public List<TransactionRecord> getUserBalanceDetails(Long loginId, Long walletId) {
        List<TransactionRecord> transactionRecords = transactionRepository.findByUserIdAndWalletId(walletId);
        return transactionRecords;
    }
}
