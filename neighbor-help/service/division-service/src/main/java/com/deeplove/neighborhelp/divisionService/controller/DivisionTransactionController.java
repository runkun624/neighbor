package com.deeplove.neighborhelp.divisionService.controller;

import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionRule;
import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionTransaction;
import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import com.deeplove.neighborhelp.divisionService.interfaces.IController.IDivisionTransactionController;
import com.deeplove.neighborhelp.divisionService.service.IDivisionRuleService;
import com.deeplove.neighborhelp.divisionService.service.IDivisionTransactionService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class DivisionTransactionController implements IDivisionTransactionController {

    @Autowired
    private IDivisionRuleService divisionRuleService;

    @Autowired
    private IDivisionTransactionService divisionTransactionService;

    /**
     * 执行分账（订单完成之后请求）
     *
     * @param divisionDto
     * @return
     */
    @Override
    public R<Boolean> division(DivisionDto divisionDto) {
        //根据区域id获取分账规则，执行分账，给用户的钱包减钱，给邻工的钱包id加钱
        List<DivisionRule> divisionDtoList = divisionRuleService.getDivisionList(divisionDto.getAeraCode()).getDivisionDtoList();
        //先给合伙人、平台、爱心基金添加记录，做事务控制
        List<DivisionTransaction> list = new ArrayList<>();
        for (DivisionRule divisionRule : divisionDtoList) {
            long money = (long) (divisionDto.getMoney() * divisionRule.getRate());
            DivisionTransaction divisionTransaction = new DivisionTransaction();
            divisionTransaction.setDivisionId(divisionRule.getId());
            divisionTransaction.setMoney(money);
            divisionTransaction.setWalletId(divisionRule.getWalletId());
            divisionTransaction.setOrderId(divisionDto.getOrderId());
            divisionTransaction.setSyncStatus(false);
            list.add(divisionTransaction);
        }
        divisionTransactionService.addDivisionTransactionList(list);
        //TODO 给邻工加钱，给用户减钱
        boolean addStatus = true;
        return R.ok(addStatus);
    }
}
