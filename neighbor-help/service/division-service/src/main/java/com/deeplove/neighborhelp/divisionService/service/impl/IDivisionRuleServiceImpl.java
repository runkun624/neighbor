package com.deeplove.neighborhelp.divisionService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.divisionService.dto.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.dto.DivisionDto;
import com.deeplove.neighborhelp.divisionService.dto.DivisionRateDto;
import com.deeplove.neighborhelp.divisionService.entity.DivisionRule;
import com.deeplove.neighborhelp.divisionService.entity.DivisionTransaction;
import com.deeplove.neighborhelp.divisionService.mapper.DivisionRuleMapper;
import com.deeplove.neighborhelp.divisionService.service.IDivisionRuleService;
import com.deeplove.neighborhelp.divisionService.service.IDivisionTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class IDivisionRuleServiceImpl extends ServiceImpl<DivisionRuleMapper, DivisionRule> implements IDivisionRuleService {

    @Autowired
    private DivisionRuleMapper divisionRuleMapper;

    @Autowired
    private IDivisionTransactionService divisionTransactionService;

    /**
     * 根据区域id获取分账list
     *
     * @param aeraCode
     * @return
     */
    @Override
    public List<DivisionRule> getDivisionList(long aeraCode) {
        LambdaQueryWrapper<DivisionRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DivisionRule::getAreaCode, aeraCode);
        queryWrapper.eq(DivisionRule::isStatus, true);
        return divisionRuleMapper.selectList(queryWrapper);
    }


    /**
     * 添加分账规则，需要做事务处理
     *
     * @param addDivisionDto
     * @return
     */
    @Transactional
    @Override
    public boolean addDivisionList(AddDivisionDto addDivisionDto) {
        List<DivisionRule> divisionRules = new ArrayList<>();
        double rateTotal = 0;
        int count = addDivisionDto.getRates().size();
        for (int i = 0; i < count; i++) {
            DivisionRateDto divisionRateDto = addDivisionDto.getRates().get(i);
            DivisionRule divisionRule = new DivisionRule();
            divisionRule.setRate(divisionRateDto.getRate());
            divisionRule.setName(addDivisionDto.getAreaName()+"分账规则");
            divisionRule.setAreaCode(addDivisionDto.getAeraCode());
            divisionRule.setWalletId(divisionRateDto.getWalletId());
            rateTotal += divisionRateDto.getRate();
        }
        if (rateTotal != 100.0) {
            log.error("各分账比例总和必须为100%！");
            return false;
        }
        return saveBatch(divisionRules);
    }

    /**
     * 分账核心接口
     *
     * @param divisionDto
     * @return
     */
    @Override
    public boolean division(DivisionDto divisionDto) {
        List<DivisionTransaction> divisionTransactions = new ArrayList<>();
        List<String> userIds = new ArrayList<>();
        if (divisionTransactionService.addDivisionTransactionList(divisionTransactions, userIds)) {
            //TODO 返回订单完成成功
            return true;
        }
        return false;
    }
}
