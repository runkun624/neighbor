package cn.mcug.communityProject.balanceService.domain.service;

import cn.mcug.communityProject.balanceService.domain.IRepository.IUserBalanceRepository;
import cn.mcug.communityProject.balanceService.domain.IRepository.IWithdrawOrderRepository;
import cn.mcug.communityProject.balanceService.domain.aggregate.UserBalance;
import cn.mcug.communityProject.balanceService.domain.aggregate.WithdrawOrder;
import cn.mcug.communityProject.balanceService.domain.vao.OrderId;
import cn.mcug.communityProject.balanceService.pojo.type.WithdrawPlatform;

public class WithdrawService {
    private IUserBalanceRepository IUserBalanceRepository;
    private IWithdrawOrderRepository IWithdrawOrderRepository;

    public WithdrawOrder executeWithdraw(
            long userId,
            int amount,
            String description,
            String platfrom
    ) {
        UserBalance userBalance = IUserBalanceRepository.findByUserId(userId);
        WithdrawOrder withdrawOrder = new WithdrawOrder(
                userId,
                amount,
                description,
                WithdrawPlatform.valueOf(platfrom)
        );
        userBalance.declineBalance(
                amount,
                description,
                new OrderId(withdrawOrder.getWithdrawId()),
                12345 /*此处应该是系统id*/
        );
        IUserBalanceRepository.save(userBalance);
        IWithdrawOrderRepository.save(withdrawOrder);

        // 此处调用第三方支付sdk
        return withdrawOrder;
    }
}
