package com.deeplove.neighborhelp.divisionService.interfaces.IController;

import com.deeplove.neighborhelp.divisionService.domain.vao.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import com.deeplove.neighborhelp.divisionService.domain.vao.UpdateDivisionRuleDto;
import com.deeplove.neighborhelp.divisionService.interfaces.vo.DivisionListVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/division")
public interface IDivisionRuleController {

    /**
     * 根据区id获取当前生效的分账规则（区别于历史区合伙人）
     *
     * @param areaCode
     * @return
     */
    @GetMapping("/getDivisionRule/{areaCode}")
    R<DivisionListVo> getDivisionRuleListByAeracode(@PathVariable long areaCode);

    /**
     * 添加分账规则
     *
     * @param addDivisionDto
     * @return
     */
    @PostMapping("/addDivisionRule")
    R addDivisionRule(@RequestBody AddDivisionDto addDivisionDto);

    /**
     * 执行分账（订单完成之后请求）
     *
     * @param divisionDto
     * @return
     */
    @PostMapping("")
    R division(@RequestBody DivisionDto divisionDto);

    /**
     * 更新分账规则，主要是更新status
     *
     * @param updateDivisionRuleDto
     * @return
     */
    @PostMapping("/updateDivisionRule")
    R updateDivisionRule(@RequestBody UpdateDivisionRuleDto updateDivisionRuleDto);
}
