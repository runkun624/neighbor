package cn.mcug.communityProject.balanceService.controller;

import cn.mcug.communityProject.balanceService.application.BalanceApplication;
import cn.mcug.communityProject.balanceService.interfaces.IController.IBalanceController;
import cn.mcug.communityProject.balanceService.interfaces.dto.TransactionDto;
import cn.mcug.communityProject.utils.response.ApiResponse;
import cn.mcug.communityProject.utils.response.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController implements IBalanceController {
    @Autowired
    private BalanceApplication balanceApplication;

    @Override
    public R<Object> createTransaction(TransactionDto transactionDto) {
        if (!balanceApplication.createTransaction(transactionDto)) {
            return R.bad(ApiResponse.USER_NOT_EXIST);
        }
        return R.fine();
    }
}
