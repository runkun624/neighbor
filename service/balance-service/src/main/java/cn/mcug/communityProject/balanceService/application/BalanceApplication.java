package cn.mcug.communityProject.balanceService.application;

import cn.mcug.communityProject.balanceService.domain.IRepository.IUserWalletRepository;
import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.interfaces.dto.TransactionDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BalanceApplication {

    @Autowired
    IUserWalletRepository userBalanceRepository;

    public boolean createTransaction(TransactionDto transactionDto) {
        TransactionRecord transactionRecord = TransactionRecord.builder()
                .walletId(transactionDto.getUserId())
                .money(transactionDto.getMoney())
                .description(transactionDto.getDealingDescription())
                .type(transactionDto.getType())
                .orderId(transactionDto.getOrderId())
                .relatedUserId(transactionDto.getFromUserId()).build();
        UserWallet userWallet = UserWallet.builder()
                .userId(transactionDto.getUserId())
                .build();
        if (transactionDto.getType().isIncome()) {
            userWallet.increaseBalance(transactionRecord);
        } else {
            userWallet.decreaseBalance(transactionRecord);
        }
        return userBalanceRepository.updateAll(userWallet);
    }
}
