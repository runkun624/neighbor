package cn.mcug.communityProject.balanceService.controller;

import cn.mcug.communityProject.balanceService.interfaces.IController.IUserBalanceController;
import cn.mcug.communityProject.balanceService.interfaces.vo.BalanceDetailVo;
import cn.mcug.communityProject.balanceService.interfaces.vo.BalanceVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UserBalanceController implements IUserBalanceController {
    @Override
    public R<BalanceVo> getUserBalance() {
        return null;
    }

    @Override
    public R<List<BalanceDetailVo>> getUserBalanceDetails() {
        return null;
    }

    @Override
    public R<Object> withdrawBalance() {
        return null;
    }
}
