package com.deeplove.neighborhelp.divisionService.interfaces.vo;

import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionRule;
import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import lombok.Data;

import java.util.List;

@Data
public class DivisionListVo {
    List<DivisionRule> divisionDtoList;
}
