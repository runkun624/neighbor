package com.deeplove.neighborhelp.balanceService.application;

import com.deeplove.community.common.core.type.TransactionType;
import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhelp.balanceService.domain.service.WalletAndTransactionService;
import com.deeplove.neighborhelp.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhelp.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhelp.balanceService.domain.entity.WithdrawOrder;
import com.deeplove.neighborhelp.balanceService.interfaces.dto.ChargeDto;
import com.deeplove.neighborhelp.balanceService.interfaces.dto.DetailsQueryDto;
import com.deeplove.neighborhelp.balanceService.interfaces.dto.TransactionDto;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SysWalletApplication {

    @Autowired
    private IUserWalletRepository userWalletRepository;
    @Autowired
    private WalletAndTransactionService walletAndTransactionService;

    /**
     * 创建交易
     *
     * @param transactionDto 交易信息
     * @return 是否成功
     */
    public boolean createTransaction(List<TransactionDto> transactionDto) {
        // 转换 dto --> entity
        List<TransactionRecord> transactionRecords = buildRecord(transactionDto);

        // 复杂的业务使用service去处理。检查流水记录是否合法。
        if (!walletAndTransactionService.verifyTransaction(transactionRecords)) {
            return false;
        }

        // 处理流水记录（缓存内处理）
        try {
            walletAndTransactionService.processAndSaveBatch(transactionRecords);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private List<TransactionRecord> buildRecord(List<TransactionDto> transactionDtos) {
        List<TransactionRecord> result = new ArrayList<>();
        for (TransactionDto transactionDto : transactionDtos) {
            String description = transactionDto.getDescription() == null
                    ? transactionDto.getType().getDescription()
                    : transactionDto.getDescription();
            Long id = transactionDto.getId() == null
                    ? IdUtils.snowflakeId()
                    : transactionDto.getId();
            TransactionRecord transactionRecord = getTransactionRecord(transactionDto, id, description);

            result.add(transactionRecord);
        }

        return result;
    }

    private static TransactionRecord getTransactionRecord(TransactionDto transactionDto, Long id, String description) {
        TransactionRecord transactionRecord = new TransactionRecord();
        transactionRecord.setId(id);
        transactionRecord.setWalletId(transactionDto.getWalletId());
        transactionRecord.setMoney(transactionDto.getMoney());
        transactionRecord.setType(transactionDto.getType());
        transactionRecord.setDescription(description);
        transactionRecord.setRelatedUserId(transactionDto.getRelatedUserId());
        transactionRecord.setOrderId(transactionDto.getBusinessId());
        transactionRecord.setSynced(false);
        return transactionRecord;
    }

    /**
     * 初始化用户钱包
     *
     * @param userId 用户ID
     * @return 是否成功
     */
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

    /**
     * 充值
     *
     * @param walletId  钱包ID
     * @param chargeDto 充值信息
     * @return 是否成功
     */
    public boolean chargeBalance(Long walletId, ChargeDto chargeDto) {
        // 检查钱包是否存在
        UserWallet userWallet = userWalletRepository.findWalletByWalletId(walletId);
        if (userWallet == null) {
            return false;
        }

        // 创建充值记录
        TransactionRecord transactionRecord = new TransactionRecord();
        transactionRecord.setId(IdUtils.snowflakeId());
        transactionRecord.setWalletId(walletId);
        transactionRecord.setMoney(chargeDto.getMoney());
        transactionRecord.setType(TransactionType.CHARGE_INCOME);
        transactionRecord.setDescription(TransactionType.CHARGE_INCOME.getDescription());
        transactionRecord.setRelatedUserId(chargeDto.getPayId());
        transactionRecord.setOrderId(userWallet.getUserId());
        transactionRecord.setSynced(true);

        try {
            // 保存充值记录（从缓存处理）
            walletAndTransactionService.processAndSaveBatch(List.of(transactionRecord));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Transactional
    public boolean withdrawBalance(Long userId, WithdrawOrder withdrawOrder) {
        Long withdrawalAmount = withdrawOrder.getMoney();
        // 检查钱包是否存在
        UserWallet userWallet = userWalletRepository.findWalletByWalletId(withdrawOrder.getWalletId());
        if (userWallet == null || !userWallet.getUserId().equals(userId) || userWallet.getBalance() <= 0) {
            return false;
        }

        // 创建提现记录
        WithdrawOrder withdrawOrderRecord = WithdrawOrder.userWithdraw(userWallet.getId(), withdrawalAmount);
        TransactionRecord transactionRecord = new TransactionRecord();
        transactionRecord.setId(IdUtils.snowflakeId());
        transactionRecord.setWalletId(withdrawOrderRecord.getWalletId());
        transactionRecord.setMoney(withdrawOrderRecord.getMoney());
        transactionRecord.setType(TransactionType.WITHDRAW_COST);
        transactionRecord.setDescription(TransactionType.WITHDRAW_COST.getDescription());
        transactionRecord.setRelatedUserId(userId);
        transactionRecord.setOrderId(withdrawOrderRecord.getId());

        try {
            // 同步缓存，扣除余额
            walletAndTransactionService.processAndSaveBatch(List.of(transactionRecord));
            // 保存提现记录
            userWalletRepository.saveWithdrawOrder(withdrawOrder);

            //todo  发起交易提现到微信
            return true;
        } catch (Exception e) {
            return false;
        }

    }

    public List<TransactionRecord> getAllBalanceDetails(DetailsQueryDto detailsQueryDto) {
        return userWalletRepository.findAllTransactions();
    }

    public boolean updateCacheToDb(Long walletId) {
        try {
            // 更新数据库
            return userWalletRepository.tryUpdateWallet(walletId);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean orderTranToWallet(Long workerId, Long money) {
        List<UserWallet> walletsByUserId = userWalletRepository.findWalletsByUserId(workerId);
        if (walletsByUserId != null && !walletsByUserId.isEmpty()) {
            UserWallet userWallet = walletsByUserId.get(0);
            // 创建充值记录
            TransactionRecord transactionRecord = new TransactionRecord();
            transactionRecord.setId(IdUtils.snowflakeId());
            transactionRecord.setWalletId(userWallet.getId());
            transactionRecord.setMoney(money);
            transactionRecord.setType(TransactionType.LL_ORDER_INCOME);
            walletAndTransactionService.processAndSaveBatch(List.of(transactionRecord));
            //todo 分账逻辑待补充
            //修改用户钱包余额
            return userWalletRepository.preIncreaseWalletById(userWallet.getId(),money);
        }
        return false;
    }
}
