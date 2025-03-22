package com.deeplove.neighborhelp.balanceService.controller;

import com.deeplove.neighborhelp.balanceService.application.TransactionApplication;
import com.deeplove.neighborhlep.balanceService.interfaces.IController.IWalletSysController;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.community.common.core.response.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * todo: 内部接口，需要鉴权
 */
@RestController
public class WalletSysController implements IWalletSysController {
    @Autowired
    private TransactionApplication transactionApplication;

    @Override
    public R<Object> createTransactions(List<TransactionDto> transactionDtos) {
        if (!transactionApplication.createTransaction(transactionDtos)) {
            return R.bad(ApiResponse.USER_NOT_EXIST);
        }
        return R.fine();
    }
}
