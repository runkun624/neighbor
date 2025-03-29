package com.deeplove.neighborhelp.balanceService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.balanceService.application.WalletAndTransactionApplication;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.interfaces.IController.IWalletUserController;
import com.deeplove.neighborhlep.balanceService.interfaces.vo.BalanceVo;
import com.deeplove.community.common.core.response.ApiResponse;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class WalletUserController implements IWalletUserController {
    @Autowired
    WalletAndTransactionApplication walletAndTransactionApplication;

    @Override
    public R<BalanceVo> getUserBalance() {
        BalanceVo balanceVo = BalanceVo.builder()
                .userWallets(walletAndTransactionApplication.getUserBalance((Long) StpUtil.getLoginId()))
                .build();
        if (balanceVo.getUserWallets() == null) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(balanceVo);
    }

    @Override
    public R<List<TransactionRecord>> getUserBalanceDetails(Long walletId) {
        List<TransactionRecord> userTransactionsList = walletAndTransactionApplication.getUserBalanceDetails(
                (Long) StpUtil.getLoginId(),
                walletId
        );
        if (userTransactionsList == null) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(userTransactionsList);
    }

    @Override
    public R<Object> withdrawBalance(Long walletId) {
        return null;
    }

    @Override
    public R<Object> rechargeBalance(Long walletId) {
        return null;
    }
}
