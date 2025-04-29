package com.deeplove.neighborhelp.divisionService.service;


import com.deeplove.neighborhelp.divisionService.domain.vao.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.domain.vao.UpdateDivisionRuleDto;
import com.deeplove.neighborhelp.divisionService.interfaces.vo.DivisionListVo;
import com.ruoyi.common.core.domain.R;

public interface IDivisionRuleService {
    /**
     * 查看分账规则
     *
     * @param areaCode 区id
     * @return 返回分账规则list
     */
    DivisionListVo getDivisionList(long areaCode);

    /**
     * 新增分账规则
     *
     * @param addDivisionDto 分账规则
     * @return
     */
    boolean addDivisionList(AddDivisionDto addDivisionDto);

    /**
     * 更新分账规则，比如换了负责人等
     *
     * @param updateDivisionRuleDto
     * @return
     */
    boolean updateDivisionRule(UpdateDivisionRuleDto updateDivisionRuleDto);
}
