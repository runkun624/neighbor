package com.deeplove.neighborhelp.divisionService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionRule;
import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionTransaction;
import com.deeplove.neighborhelp.divisionService.domain.enums.DivisionRoleTypeEnum;
import com.deeplove.neighborhelp.divisionService.domain.vao.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionRateDto;
import com.deeplove.neighborhelp.divisionService.interfaces.vo.DivisionListVo;
import com.deeplove.neighborhelp.divisionService.mapper.DivisionRuleMapper;
import com.deeplove.neighborhelp.divisionService.service.IDivisionRuleService;
import com.deeplove.neighborhelp.divisionService.service.IDivisionTransactionService;
import com.ruoyi.common.core.domain.R;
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
    public R<DivisionListVo> getDivisionList(long aeraCode) {
        LambdaQueryWrapper<DivisionRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DivisionRule::getAreaCode, aeraCode);
        queryWrapper.eq(DivisionRule::isStatus, true);
        DivisionListVo divisionListVo = new DivisionListVo();
        divisionListVo.setDivisionDtoList(divisionRuleMapper.selectList(queryWrapper));
        return R.ok(divisionListVo);
    }


    /**
     * 添加分账规则，需要做事务处理
     *
     * @param addDivisionDto
     * @return
     */
    @Transactional
    @Override
    public R addDivisionList(AddDivisionDto addDivisionDto) {
        List<DivisionRule> divisionRules = new ArrayList<>();
        double rateTotal = 0;
        int count = addDivisionDto.getRateList().size();
        for (int i = 0; i < count; i++) {
            DivisionRateDto requestDto = addDivisionDto.getRateList().get(i);
            DivisionRule insertDto = new DivisionRule();
            insertDto.setRate(requestDto.getRate());
            insertDto.setName(addDivisionDto.getAreaName() + DivisionRoleTypeEnum.getByCode(requestDto.getRoleType()).getDescription() + "分账规则");
            insertDto.setAreaCode(addDivisionDto.getAeraCode());
            insertDto.setWalletId(requestDto.getWalletId());
            insertDto.setStatus(true);
            rateTotal += requestDto.getRate();
            divisionRules.add(insertDto);
        }
        if (rateTotal >= 100.0) {
            log.error("各分账比例(除去邻工)总和必须小于100%！");
            return R.fail();
        }
        if (saveBatch(divisionRules)) {
            return R.ok();
        }
        return R.fail();
    }

    /**
     * 分账核心接口
     *
     * @param divisionDto
     * @return
     */
    @Override
    public R division(DivisionDto divisionDto) {
        List<DivisionTransaction> divisionTransactions = new ArrayList<>();
        List<String> userIds = new ArrayList<>();
        if (divisionTransactionService.addDivisionTransactionList(divisionTransactions, userIds)) {
            //TODO 返回订单完成成功
            return R.ok();
        }
        return R.fail();
    }
}
