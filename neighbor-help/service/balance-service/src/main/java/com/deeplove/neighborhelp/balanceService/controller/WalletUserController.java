package com.deeplove.neighborhelp.balanceService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.balanceService.application.SysWalletApplication;
import com.deeplove.neighborhelp.balanceService.application.UserWalletApplication;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.domain.entity.WithdrawOrder;
import com.deeplove.neighborhlep.balanceService.interfaces.IController.IWalletUserController;
import com.deeplove.neighborhlep.balanceService.interfaces.vo.BalanceVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
public class WalletUserController implements IWalletUserController {
    @Autowired
    private UserWalletApplication userWalletApplication;
    @Autowired
    private SysWalletApplication sysWalletApplication;

    @Override
    public R<BalanceVo> getUserBalance() {
        BalanceVo balanceVo = BalanceVo.builder()
                .userWallets(userWalletApplication.getUserBalance((Long) StpUtil.getLoginId()))
                .build();
        if (balanceVo.getUserWallets() == null) {
            return R.fail();
        }
        return R.ok(balanceVo);
    }

    @Override
    public R<List<TransactionRecord>> getUserBalanceDetails(Long walletId) {
        List<TransactionRecord> userTransactionsList = userWalletApplication.getUserBalanceDetails(
                (Long) StpUtil.getLoginId(),
                walletId
        );

        if (userTransactionsList == null) {
            return R.fail();
        }
        for (TransactionRecord transactionRecord : userTransactionsList) {
            transactionRecord.setHappenedTimeT(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(transactionRecord.getHappenedTime())));
        }
        return R.ok(userTransactionsList);
    }

    @Override
    public R<Object> withdrawBalance(WithdrawOrder withdrawOrder) {
        //todo: 合伙人角色的提现只能发起后由管理员审核，由管理员进行转账
        // 不走跑批流程，这里需要完善这个逻辑
        Long userId = (Long) StpUtil.getLoginId();
        if (!sysWalletApplication.withdrawBalance(userId, withdrawOrder)) {
            return R.fail();
        }
        return R.ok();
    }

}
