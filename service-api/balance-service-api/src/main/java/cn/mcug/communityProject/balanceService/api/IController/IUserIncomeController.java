package cn.mcug.communityProject.balanceService.api.IController;

import cn.mcug.communityProject.balanceService.api.pojo.UserIncomeVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.web.bind.annotation.GetMapping;

public interface IUserIncomeController {
    @GetMapping("/income")
    R<UserIncomeVo> getUserIncome();
}
