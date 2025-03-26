package com.deeplove.neighborhelp.divisionService.service;


import com.deeplove.neighborhelp.divisionService.dto.AddDivisionDto;
import com.deeplove.neighborhelp.divisionService.dto.DivisionDto;
import com.deeplove.neighborhelp.divisionService.dto.DivisionRateDto;
import com.deeplove.neighborhelp.divisionService.entity.DivisionRule;

import java.util.List;

public interface IDivisionRuleService {
    List<DivisionRule> getDivisionList(long aeraCode);

    boolean addDivisionList(AddDivisionDto addDivisionDto);

    boolean division(DivisionDto divisionDto);
}
