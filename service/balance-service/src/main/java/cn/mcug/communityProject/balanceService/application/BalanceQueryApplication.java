package cn.mcug.communityProject.balanceService.application;

import cn.mcug.communityProject.balanceService.domain.IRepository.IUserWalletRepository;
import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.interfaces.vo.BalanceVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BalanceQueryApplication {
    private IUserWalletRepository userWalletRepository;

    public BalanceVo getUserBalance(Long loginId) {
        List<UserWallet> userWallets = userWalletRepository.findByUserId(loginId);
        return BalanceVo.builder()
                .userWallets(userWallets)
                .build();
    }

    public List<TransactionRecord> getUserBalanceDetails(Long loginId) {
        List<TransactionRecord> transactionRecords = userWalletRepository.findBalanceDetailsByUserId(loginId);
        return transactionRecords;
    }
}
