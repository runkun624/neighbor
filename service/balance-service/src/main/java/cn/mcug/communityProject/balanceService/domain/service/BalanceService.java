package cn.mcug.communityProject.balanceService.domain.service;

import cn.mcug.communityProject.balanceService.domain.IRepository.IUserBalanceRepository;
import cn.mcug.communityProject.balanceService.domain.aggregate.UserBalance;
import cn.mcug.communityProject.balanceService.domain.vao.OrderId;

public class BalanceService {
    private IUserBalanceRepository IUserBalanceRepository;

    public void increaseBalance(
            long userId,
            int amount,
            OrderId orderId,
            String description,
            long fromUserId
    ) {
        UserBalance balance = IUserBalanceRepository.findByUserId(userId);
        if (balance == null) {
            balance = UserBalance.builder()
                    .userId(userId)
                    .build();
        }
        balance.increaseBalance(amount, description, orderId, fromUserId);
        IUserBalanceRepository.saveTransactions(balance.getPendingRecords());
        IUserBalanceRepository.save(balance);
    }

    public void declineBalance(
            long userId,
            int amount,
            OrderId orderId,
            String description,
            long fromUserId
    ) {
        UserBalance balance = IUserBalanceRepository.findByUserId(userId);
        if (balance == null) {
            balance = UserBalance.builder()
                    .userId(userId)
                    .build();
        }
        // todo: 处理用户余额不足的情况
        balance.declineBalance(amount, description, orderId, fromUserId);
        IUserBalanceRepository.saveTransactions(balance.getPendingRecords());
        IUserBalanceRepository.save(balance);
    }
}
