package com.deeplove.neighborhelp.divisionService.controller;

import com.deeplove.neighborhelp.divisionService.dto.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.dto.DivisionDto;
import com.deeplove.neighborhelp.divisionService.dto.UpdateDivisionRuleDto;
import com.deeplove.neighborhelp.divisionService.entity.DivisionRule;
import com.deeplove.neighborhelp.divisionService.service.IDivisionRuleService;
import com.ruoyi.common.core.web.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/division")
public class DivisionRuleController extends BaseController {
    @Autowired
    private IDivisionRuleService divisionRuleService;

    /**
     * 根据区id获取当前生效的分账规则（区别于历史区合伙人）
     *
     * @param areaCode
     * @return
     */
    @GetMapping("/getDivisionRule/{areaCode}")
    public List<DivisionRule> getDivisionRuleListByAeracode(@PathVariable long areaCode) {
        return divisionRuleService.getDivisionList(areaCode);
    }

    /**
     * 添加分账规则
     *
     * @param addDivisionDto
     * @return
     */
    @PostMapping("/addDivisionRule")
    public boolean addDivisionRule(@RequestBody AddDivisionDto addDivisionDto) {
        return divisionRuleService.addDivisionList(addDivisionDto);
    }

    /**
     * 执行分账（订单完成之后请求）
     *
     * @param divisionDto
     * @return
     */
    @PostMapping("")
    public boolean division(@RequestBody DivisionDto divisionDto) {
        return divisionRuleService.division(divisionDto);
    }

    /**
     * 更新分账规则，主要是更新status
     *
     * @param updateDivisionRuleDto
     * @return
     */
    @PostMapping("/updateDivisionRule")
    public boolean updateDivisionRule(@RequestBody UpdateDivisionRuleDto updateDivisionRuleDto) {
        //根据当前区号查询
        return false;
    }
}
