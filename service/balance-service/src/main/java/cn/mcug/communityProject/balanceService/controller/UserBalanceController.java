package cn.mcug.communityProject.balanceService.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.mcug.communityProject.balanceService.application.BalanceQueryApplication;
import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.interfaces.IController.IUserBalanceController;
import cn.mcug.communityProject.balanceService.interfaces.vo.BalanceVo;
import cn.mcug.communityProject.utils.response.ApiResponse;
import cn.mcug.communityProject.utils.response.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UserBalanceController implements IUserBalanceController {
    @Autowired
    BalanceQueryApplication balanceQueryApplication;

    @Override
    public R<BalanceVo> getUserBalance() {
        BalanceVo balanceVo = balanceQueryApplication.getUserBalance((Long) StpUtil.getLoginId());
        if (balanceVo == null) {
            return R.bad(ApiResponse.USER_NOT_EXIST);
        }
        return R.fine(balanceVo);
    }

    @Override
    public R<List<TransactionRecord>> getUserBalanceDetails() {
        List<TransactionRecord> userTransactionsVoList = balanceQueryApplication.getUserBalanceDetails((Long) StpUtil.getLoginId());
        return null;
    }

    @Override
    public R<Object> withdrawBalance() {
        return null;
    }
}
