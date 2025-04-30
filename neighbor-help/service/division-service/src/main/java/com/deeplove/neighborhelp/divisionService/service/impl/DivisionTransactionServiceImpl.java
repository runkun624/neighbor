package com.deeplove.neighborhelp.divisionService.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionRule;
import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionTransaction;
import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import com.deeplove.neighborhelp.divisionService.mapper.DivisionTransactionMapper;
import com.deeplove.neighborhelp.divisionService.service.IDivisionRuleService;
import com.deeplove.neighborhelp.divisionService.service.IDivisionTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DivisionTransactionServiceImpl extends ServiceImpl<DivisionTransactionMapper, DivisionTransaction> implements IDivisionTransactionService {

    @Autowired
    private IDivisionRuleService divisionRuleService;

    /**
     * @param divisionDto
     * @return
     */
    @Override
    public boolean addDivisionTransactionList(DivisionDto divisionDto) {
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
        return saveBatch(list);
    }
}
