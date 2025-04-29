package com.deeplove.neighborhelp.divisionService.controller;


import com.deeplove.neighborhelp.divisionService.domain.vao.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.domain.vao.UpdateDivisionRuleDto;
import com.deeplove.neighborhelp.divisionService.interfaces.IController.IDivisionRuleController;
import com.deeplove.neighborhelp.divisionService.interfaces.vo.DivisionListVo;
import com.deeplove.neighborhelp.divisionService.service.IDivisionRuleService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 分账规则
 */
@RestController
public class DivisionRuleController implements IDivisionRuleController {

    @Autowired
    private IDivisionRuleService divisionRuleService;

    /**
     * 根据区id获取当前生效的分账规则（区别于历史区合伙人）
     *
     * @param areaCode
     * @return
     */
    @GetMapping("/getDivisionRule/{areaCode}")
    public R<DivisionListVo> getDivisionRuleListByAeracode(@PathVariable long areaCode) {
        return R.ok(divisionRuleService.getDivisionList(areaCode));
    }

    /**
     * 添加分账规则
     *
     * @param addDivisionDto
     * @return
     */
    @Override
    public R<Boolean> addDivisionRule(AddDivisionDto addDivisionDto) {
        if (divisionRuleService.addDivisionList(addDivisionDto)) {
            return R.ok(true);
        } else {
            return R.ok(false);
        }
    }


    /**
     * 更新分账规则，主要是更新status
     *
     * @param updateDivisionRuleDto
     * @return
     */
    @Override
    public R<Boolean> updateDivisionRule(UpdateDivisionRuleDto updateDivisionRuleDto) {
        if (divisionRuleService.updateDivisionRule(updateDivisionRuleDto)) {
            return R.ok(true);
        } else {
            return R.ok(false);
        }
    }


}
