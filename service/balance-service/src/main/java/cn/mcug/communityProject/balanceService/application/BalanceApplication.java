package cn.mcug.communityProject.balanceService.application;

import cn.mcug.communityProject.balanceService.domain.aggregate.UserBalance;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.interfaces.dto.DealingDto;
import org.springframework.stereotype.Service;

@Service
public class BalanceApplication {
    public void declineBalance(DealingDto dealingDto) {
        UserBalance balance = UserBalance.builder()
                .userId(dealingDto.getUserId())
                .build();
        TransactionRecord transactionRecord = TransactionRecord.builder()
                .money(dealingDto.getMoney())
                .dealingDescription(dealingDto.getDealingDescription())
                .orderId(dealingDto.getOrderId())
                .fromUserId(dealingDto.getFromUserId())
                .build();
    }
}
