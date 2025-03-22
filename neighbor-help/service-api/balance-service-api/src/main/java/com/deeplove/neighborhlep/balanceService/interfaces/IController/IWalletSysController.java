package com.deeplove.neighborhlep.balanceService.interfaces.IController;

import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.deeplove.community.common.core.response.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface IWalletSysController {
    String PREFIX = "/wallet/transactions";

    @PostMapping(PREFIX)
    R<Object> createTransactions(@RequestBody List<TransactionDto> transactionDtos);
}
