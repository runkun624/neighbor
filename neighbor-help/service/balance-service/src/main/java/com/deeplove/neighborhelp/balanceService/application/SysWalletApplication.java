package com.deeplove.neighborhelp.balanceService.application;

import com.deeplove.community.common.core.type.TransactionType;
import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhelp.balanceService.domain.service.WalletAndTransactionService;
import com.deeplove.neighborhlep.balanceService.domain.entity.WithdrawOrder;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.ChargeDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class SysWalletApplication {

    @Autowired
    private IUserWalletRepository userWalletRepository;
    @Autowired
    private WalletAndTransactionService walletAndTransactionService;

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

        // 处理流水记录（缓存内处理）
        walletAndTransactionService.processAndSaveBatch(transactionRecords);
        return true;
    }

    public boolean initUserWallet(Long userId) {
        if (userWalletRepository.findWalletsByUserId(userId) != null) {
            return true;
        }
        UserWallet userWallet = UserWallet.builder()
                .id(IdUtils.snowflakeId())
                .userId(userId)
                .balance(0L)
                .lastWithdrawTime(null)
                .build();
        return userWalletRepository.insertWallet(userWallet);
    }

    public boolean chargeBalance(Long walletId, ChargeDto chargeDto) {
        // 检查钱包是否存在
        UserWallet userWallet = userWalletRepository.findWalletByWalletId(walletId);
        if (userWallet == null) {
            return false;
        }

        // 创建充值记录
        TransactionRecord transactionRecord = TransactionRecord.builder()
                .id(IdUtils.snowflakeId())
                .walletId(walletId)
                .money(chargeDto.getMoney())
                .type(TransactionType.CHARGE_INCOME)
                .description(TransactionType.CHARGE_INCOME.getDescription())
                .orderId(chargeDto.getPayId())
                .relatedUserId(userWallet.getUserId())
                .synced(true)
                .build();

        // 保存充值记录（从缓存处理）
        walletAndTransactionService.processAndSaveBatch(List.of(transactionRecord));
        return true;
    }

    @Transactional
    public boolean withdrawBalance(Long userId, Long walletId) {
        // 检查钱包是否存在
        UserWallet userWallet = userWalletRepository.findWalletByWalletId(walletId);
        if (userWallet == null || !userWallet.getUserId().equals(userId) || userWallet.getBalance() <= 0) {
            return false;
        }

        // 创建提现记录
        WithdrawOrder withdrawOrder = WithdrawOrder.userWithdraw(userWallet.getUserId(), userWallet.getBalance());
        TransactionRecord transactionRecord = TransactionRecord.builder()
                .id(IdUtils.snowflakeId())
                .walletId(withdrawOrder.getWalletId())
                .money(withdrawOrder.getMoney())
                .type(TransactionType.WITHDRAW_COST)
                .description(TransactionType.WITHDRAW_COST.getDescription())
                .relatedUserId(userId)
                .orderId(withdrawOrder.getId())
                .build();

        // 同步缓存，扣除余额
        walletAndTransactionService.processAndSaveBatch(List.of(transactionRecord));

        // 保存提现记录
        userWalletRepository.saveWithdrawOrder(withdrawOrder);
        return true;
    }
}
