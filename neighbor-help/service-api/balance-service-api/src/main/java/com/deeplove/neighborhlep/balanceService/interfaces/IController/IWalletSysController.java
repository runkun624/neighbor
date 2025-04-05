package com.deeplove.neighborhlep.balanceService.interfaces.IController;

import com.deeplove.neighborhlep.balanceService.interfaces.dto.ChargeDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

public interface IWalletSysController {
    String PREFIX = "/wallet/transactions";

    @PostMapping(PREFIX)
    R<Object> createTransactions(@RequestBody List<TransactionDto> transactionDtos);

    /**
     * 用户充值
     *
     * @return 充值结果
     */
    @PostMapping("/wallet/{walletId}/charge")
    R<Object> rechargeBalance(@PathVariable Long walletId, @RequestBody ChargeDto chargeDto);
}
