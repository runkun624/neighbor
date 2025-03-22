package com.deeplove.neighborhelp.balanceService.application;

import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhelp.balanceService.domain.service.WalletAndTransactionService;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionApplication {

    @Autowired
    IUserWalletRepository userBalanceRepository;
    @Autowired
    WalletAndTransactionService walletAndTransactionService;

    /**
     * 创建交易
     * todo: 事务
     *
     * @param transactionDto 交易信息
     * @return 是否成功
     */
    @Transactional
    public boolean createTransaction(List<TransactionDto> transactionDto) {
        // 转换 dto --> entity
        List<TransactionRecord> transactionRecords = TransactionRecord.from(transactionDto);

        // 复杂的业务使用service去处理。检查流水记录是否合法。
        if (!walletAndTransactionService.verifyTransaction(transactionRecords)) {
            return false;
        }

        // 转换为用户钱包，并将流水记录传入钱包，由用户钱包根据流水记录去做增钱减钱
        List<UserWallet> userWallets = transactionRecords.stream().map(transactionRecord -> {
            UserWallet userWallet = transactionRecord.getType().isIncome() ?
                    UserWallet.builder().id(transactionRecord.getWalletId()).build() :
                    userBalanceRepository.findWalletById(transactionRecord.getId());
            userWallet.processTransaction(transactionRecord);
            return userWallet;
        }).toList();

        // 保存
        return walletAndTransactionService.saveAllBatch(userWallets);
    }
}
