package com.deeplove.neighborhelp.balanceService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.balanceService.application.SysWalletApplication;
import com.deeplove.neighborhelp.balanceService.application.UserWalletApplication;
import com.deeplove.neighborhelp.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhelp.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhelp.balanceService.domain.entity.WithdrawOrder;
import com.deeplove.neighborhelp.balanceService.interfaces.IController.IWalletUserController;
import com.deeplove.neighborhelp.balanceService.interfaces.vo.BalanceVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class WalletUserController implements IWalletUserController {
    @Autowired
    private UserWalletApplication userWalletApplication;
    @Autowired
    private SysWalletApplication sysWalletApplication;

    @Override
    public R<BalanceVo> getUserBalance() {
        List<UserWallet> userBalance = userWalletApplication.getUserBalance(Long.valueOf((String) StpUtil.getLoginId()));
        BalanceVo balanceVo = BalanceVo.builder().userWallets(userBalance).build();
        if (balanceVo.getUserWallets() == null) {
            return R.fail("当前用户无钱包信息，请创建钱包或联系管理员");
        }
        return R.ok(balanceVo);
    }

    @Override
    public R<List<TransactionRecord>> getUserBalanceDetails(Long walletId) {
        List<TransactionRecord> userTransactionsList = userWalletApplication.getUserBalanceDetails(walletId);
        if (userTransactionsList == null) {
            return R.fail("暂无用户收支明细");
        }

        return R.ok(userTransactionsList);
    }

    @Override
    public R<Object> withdrawBalance(WithdrawOrder withdrawOrder) {
        //todo: 合伙人角色的提现只能发起后由管理员审核，由管理员进行转账;暂不考虑合伙人
        // todo 不走跑批流程，这里需要完善这个逻辑;未处理最后提现到账的动作
        Long userId = Long.valueOf((String)StpUtil.getLoginId());
        if (!sysWalletApplication.withdrawBalance(userId, withdrawOrder)) {
            return R.fail("用户余额不足或用户钱包信息不存在，提现失败");
        }
        return R.ok("提现成功");
    }

}
