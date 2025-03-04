package cn.mcug.communityProject.balanceService.interfaces.IController;

import cn.mcug.communityProject.balanceService.interfaces.dto.TransactionDto;
import cn.mcug.communityProject.utils.response.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface IBalanceController {
    String PREFIX = "/transaction";

    @PostMapping(PREFIX)
    R<Object> createTransaction(@RequestBody TransactionDto transactionDto);
}
