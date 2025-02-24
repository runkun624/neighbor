package cn.mcug.communityProject.balanceService.api.IController;

import cn.mcug.communityProject.balanceService.pojo.dto.DealingDto;
import cn.mcug.communityProject.utils.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface IBalanceController {
    @PostMapping("/decline")
    R<Object> declineBalance(@RequestBody DealingDto dealingDto);

    @PostMapping("/increase")
    R<Object> increaseBalance(@RequestBody DealingDto dealingDto);
}
