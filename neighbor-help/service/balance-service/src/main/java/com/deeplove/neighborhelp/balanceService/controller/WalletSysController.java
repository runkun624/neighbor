package com.deeplove.neighborhelp.balanceService.controller;

import com.deeplove.neighborhelp.balanceService.application.SysWalletApplication;
import com.deeplove.neighborhelp.balanceService.application.UserWalletApplication;
import com.deeplove.neighborhlep.balanceService.interfaces.IController.IWalletSysController;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.ChargeDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.deeplove.community.common.core.response.ApiResponse;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * todo: 内部接口，需要鉴权
 */
@RestController
public class WalletSysController implements IWalletSysController {
    @Autowired
    private SysWalletApplication sysWalletApplication;

    @Override
    public R<Object> createTransactions(List<TransactionDto> transactionDtos) {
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

    /**
     * 创建用户钱包
     * 监听用户注册事件
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    @KafkaListener(topics = "user-register")
    public boolean initUserWallet(@Payload Long userId) {
        return userId != null && sysWalletApplication.initUserWallet(userId);
    }
}
