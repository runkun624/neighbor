package cn.mcug.communityProject.balanceService.domain.service;

import cn.mcug.communityProject.balanceService.domain.IRepository.IUserWalletRepository;
import cn.mcug.communityProject.balanceService.domain.IRepository.IWithdrawOrderRepository;
import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
import cn.mcug.communityProject.balanceService.domain.entity.WithdrawOrder;
import cn.mcug.communityProject.balanceService.domain.vao.OrderId;
import cn.mcug.communityProject.utils.type.WithdrawPlatform;

public class WithdrawService {
    private IUserWalletRepository IUserWalletRepository;
    private IWithdrawOrderRepository IWithdrawOrderRepository;

    public WithdrawOrder executeWithdraw(
            long userId,
            int amount,
            String description,
            String platfrom
    ) {
        List<UserWallet> userWallet = IUserWalletRepository.findByUserId(userId);
        WithdrawOrder withdrawOrder = new WithdrawOrder(
                userId,
                amount,
                description,
                WithdrawPlatform.valueOf(platfrom)
        );
        userWallet.declineBalance(
                amount,
                description,
                new OrderId(withdrawOrder.getId()),
                12345 /*此处应该是系统id*/
        );
        IUserWalletRepository.save(userWallet);
        IWithdrawOrderRepository.save(withdrawOrder);

        // 此处调用第三方支付sdk
        return withdrawOrder;
    }
}
