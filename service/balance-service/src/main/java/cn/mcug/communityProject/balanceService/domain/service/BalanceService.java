package cn.mcug.communityProject.balanceService.domain.service;

import cn.mcug.communityProject.balanceService.domain.IRepository.IUserWalletRepository;
import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
import cn.mcug.communityProject.balanceService.domain.vao.OrderId;

public class BalanceService {
    private IUserWalletRepository IUserWalletRepository;

    public void increaseBalance(
            long userId,
            int amount,
            OrderId orderId,
            String description,
            long fromUserId
    ) {
        UserWallet balance = IUserWalletRepository.findByUserId(userId);
        if (balance == null) {
            balance = UserWallet.builder()
                    .userId(userId)
                    .build();
        }
        balance.increaseBalance(amount, description, orderId, fromUserId);
        IUserWalletRepository.saveTransactions(balance.getTransactionRecords());
        IUserWalletRepository.save(balance);
    }

    public void declineBalance(
            long userId,
            int amount,
            OrderId orderId,
            String description,
            long fromUserId
    ) {
        UserWallet balance = IUserWalletRepository.findByUserId(userId);
        if (balance == null) {
            balance = UserWallet.builder()
                    .userId(userId)
                    .build();
        }
        // todo: 处理用户余额不足的情况
        balance.declineBalance(amount, description, orderId, fromUserId);
        IUserWalletRepository.saveTransactions(balance.getTransactionRecords());
        IUserWalletRepository.save(balance);
    }
}
