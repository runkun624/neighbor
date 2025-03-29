package com.deeplove.neighborhelp.divisionService.service;


import com.deeplove.neighborhelp.divisionService.domain.vao.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import com.deeplove.neighborhelp.divisionService.interfaces.vo.DivisionListVo;
import com.ruoyi.common.core.domain.R;

public interface IDivisionRuleService {
    /**
     * 查看分账规则
     *
     * @param aeraCode 区id
     * @return 返回分账规则list
     */
    R<DivisionListVo> getDivisionList(long aeraCode);

    /**
     * 新增分账规则
     *
     * @param addDivisionDto 分账规则
     * @return
     */
    R addDivisionList(AddDivisionDto addDivisionDto);

    /**
     * 分账（订单完成之后调用）
     *
     * @param divisionDto
     * @return
     */
    R division(DivisionDto divisionDto);
}
