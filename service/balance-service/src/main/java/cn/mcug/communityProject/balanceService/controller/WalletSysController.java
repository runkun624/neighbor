package cn.mcug.communityProject.balanceService.controller;

import cn.mcug.communityProject.balanceService.application.TransactionApplication;
import cn.mcug.communityProject.balanceService.interfaces.IController.IWalletSysController;
import cn.mcug.communityProject.balanceService.interfaces.dto.TransactionDto;
import cn.mcug.communityProject.common.core.response.ApiResponse;
import cn.mcug.communityProject.common.core.response.R;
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
