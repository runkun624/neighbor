package com.deeplove.neighborhelp.balanceService.controller;

import com.deeplove.community.common.core.constant.KafkaTopicConstant;
import com.deeplove.neighborhelp.balanceService.application.SysWalletApplication;
import com.deeplove.neighborhelp.balanceService.application.UserWalletApplication;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.domain.entity.WithdrawOrder;
import com.deeplove.neighborhlep.balanceService.interfaces.IController.IWalletSysController;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.ChargeDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.DetailsQueryDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.deeplove.community.common.core.response.ApiResponse;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * todo: 内部接口，需要鉴权
 */
@RestController
public class WalletSysController implements IWalletSysController {
    @Autowired
    private SysWalletApplication sysWalletApplication;


    @Override
    public R<List<TransactionRecord>> getAllBalanceDetails(DetailsQueryDto detailsQueryDto) {
        List<TransactionRecord> transactionRecords = sysWalletApplication.getAllBalanceDetails(detailsQueryDto);
        return null;
    }

    @Override
    public R<Object> createTransactions(List<TransactionDto> transactionDtos) throws RuntimeException {
        if (!sysWalletApplication.createTransaction(transactionDtos)) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(), ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<Object> rechargeBalance(Long walletId, ChargeDto chargeDto) {
        if (!sysWalletApplication.chargeBalance(walletId, chargeDto)) {
            return R.fail();
        }
        return R.ok();
    }

    @Override
    @KafkaListener(topics = KafkaTopicConstant.USER_REGISTER_TOPIC)
    public boolean initUserWallet(@Payload Long userId) {
        return userId != null && sysWalletApplication.initUserWallet(userId);
    }

    @Override
    @KafkaListener(topics = KafkaTopicConstant.WALLET_UPDATE_CACHE_TO_DB_TOPIC)
    public boolean updateCacheToDb(Long walletId) {
        return sysWalletApplication.updateCacheToDb(walletId);
    }

    @Override
    public boolean transferWithdrawOrder() {
        //todo：定时任务，发起微信转账
        // withdrawOrder.isInitiate() == false 的需要发起微信转账
        // 转账成功后，更新 withdrawOrder.isInitiate() == true
        return false;
    }

    @Override
    public boolean batchTransactionProcess() {
        //todo： 定时任务：每日交易记录跑批，刷新缓存到数据库
        // 先刷新缓存到数据库
        // 再更新交易记录 transactionRecord.isSynced() == false 的需要更新到数据库
        // 更新成功后，更新 transactionRecord.isSynced() == true
        return false;
    }


}
