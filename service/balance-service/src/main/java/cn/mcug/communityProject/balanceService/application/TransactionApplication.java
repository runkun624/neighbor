package cn.mcug.communityProject.balanceService.application;

import cn.mcug.communityProject.balanceService.domain.IRepository.IUserWalletRepository;
import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.domain.service.WalletAndTransactionService;
import cn.mcug.communityProject.balanceService.interfaces.dto.TransactionDto;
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
        List<TransactionRecord> transactionRecords = TransactionRecord.from(transactionDto);
        if (!walletAndTransactionService.verifyTransaction(transactionRecords)) {
            return false;
        }

        List<UserWallet> userWallets = transactionRecords.stream().map(transactionRecord -> {
            UserWallet userWallet = transactionRecord.getType().isIncome() ?
                    UserWallet.builder().id(transactionRecord.getWalletId()).build() :
                    userBalanceRepository.findWalletById(transactionRecord.getId());
            userWallet.processTransaction(transactionRecord);
            return userWallet;
        }).toList();

        return walletAndTransactionService.saveAllBatch(userWallets);
    }
}
