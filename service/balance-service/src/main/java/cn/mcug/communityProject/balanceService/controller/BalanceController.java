package cn.mcug.communityProject.balanceService.controller;

import cn.mcug.communityProject.balanceService.application.BalanceApplication;
import cn.mcug.communityProject.balanceService.interfaces.IController.IBalanceController;
import cn.mcug.communityProject.balanceService.interfaces.dto.DealingDto;
import cn.mcug.communityProject.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController implements IBalanceController {
    @Autowired
    private BalanceApplication balanceApplication;

    @Override
    public R<Object> declineBalance(DealingDto dealingDto) {
        balanceApplication.declineBalance(dealingDto);
        return null;
    }

    @Override
    public R<Object> increaseBalance(DealingDto dealingDto) {
        return null;
    }
}
