package cn.mcug.communityProject.balanceService.interfaces.IController;

import cn.mcug.communityProject.balanceService.interfaces.dto.TransactionDto;
import cn.mcug.communityProject.common.core.response.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface IWalletSysController {
    String PREFIX = "/wallet/transactions";

    @PostMapping(PREFIX)
    R<Object> createTransactions(@RequestBody List<TransactionDto> transactionDtos);
}
