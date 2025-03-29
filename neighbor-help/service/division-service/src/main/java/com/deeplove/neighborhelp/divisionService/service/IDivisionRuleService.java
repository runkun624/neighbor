package com.deeplove.neighborhelp.divisionService.service;


import com.deeplove.neighborhelp.divisionService.dto.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.dto.DivisionDto;
import com.deeplove.neighborhelp.divisionService.dto.DivisionRateDto;
import com.deeplove.neighborhelp.divisionService.entity.DivisionRule;

import java.util.List;

public interface IDivisionRuleService {
    /**
     * 查看分账规则
     *
     * @param aeraCode 区id
     * @return 返回分账规则list
     */
    List<DivisionRule> getDivisionList(long aeraCode);

    /**
     * 新增分账规则
     *
     * @param addDivisionDto 分账规则
     * @return
     */
    boolean addDivisionList(AddDivisionDto addDivisionDto);

    /**
     * 分账（订单完成之后调用）
     *
     * @param divisionDto
     * @return
     */
    boolean division(DivisionDto divisionDto);
}
