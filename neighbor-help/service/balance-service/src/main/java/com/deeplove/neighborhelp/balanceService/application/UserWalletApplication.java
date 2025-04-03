package com.deeplove.neighborhelp.balanceService.application;

import com.deeplove.community.common.core.type.TransactionType;
import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhelp.balanceService.domain.service.WalletAndTransactionService;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.domain.entity.WithdrawOrder;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.ChargeDto;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserWalletApplication {
    @Autowired
    private IUserWalletRepository userWalletRepository;
    @Autowired
    private WalletAndTransactionService walletAndTransactionService;

    public List<UserWallet> getUserBalance(Long loginId) {
        List<UserWallet> userWallets = userWalletRepository.findWalletsByUserId(loginId);
        return userWallets;
    }

    public List<TransactionRecord> getUserBalanceDetails(Long loginId, Long walletId) {
        List<TransactionRecord> transactionRecords = userWalletRepository.findTransactionsByWalletId(walletId);
        return transactionRecords;
    }
}
