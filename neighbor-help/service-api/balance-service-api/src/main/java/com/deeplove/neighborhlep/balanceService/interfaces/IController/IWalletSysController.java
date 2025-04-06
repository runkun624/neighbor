package com.deeplove.neighborhlep.balanceService.interfaces.IController;

import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.ChargeDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.DetailsQueryDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.ruoyi.common.core.domain.R;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

public interface IWalletSysController {
    String PREFIX = "/wallet/sys";

    /**
     * 获取系统所有余额信息
     *
     * @return 钱包余额信息
     */
    @PostMapping(PREFIX + "/details")
    R<List<TransactionRecord>> getAllBalanceDetails(@RequestBody DetailsQueryDto detailsQueryDto);

    /**
     * 创建交易，操作用户钱包
     *
     * @param transactionDtos 交易列表
     */
    @PostMapping(PREFIX)
    R<Object> createTransactions(@RequestBody List<TransactionDto> transactionDtos) throws RuntimeException;

    /**
     * 用户充值
     *
     * @return 充值结果
     */
    @PostMapping("/wallet/{walletId}/charge")
    R<Object> rechargeBalance(@PathVariable Long walletId, @RequestBody ChargeDto chargeDto);

    /**
     * 创建用户钱包
     * 监听用户注册事件
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean initUserWallet(@Payload Long userId);

    /**
     * 事件更新缓存到数据库
     *
     * @param walletId 钱包ID
     * @return 是否成功
     */
    boolean updateCacheToDb(@Payload Long walletId);

    /**
     * 定时任务：发起微信转账
     */
    boolean transferWithdrawOrder();

    /**
     * 定时任务：每日交易记录跑批，刷新缓存到数据库
     *
     */
    boolean batchTransactionProcess();
}
