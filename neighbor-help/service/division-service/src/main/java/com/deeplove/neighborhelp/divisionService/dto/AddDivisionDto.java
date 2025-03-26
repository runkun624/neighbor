package com.deeplove.neighborhelp.divisionService.dto;

import com.deeplove.neighborhelp.divisionService.divisionEnum.DivisionEnum;
import lombok.Data;

import java.util.List;

@Data
public class AddDivisionDto {
    /**
     * 区号
     */
    private long aeraCode;
    /**
     * 区名：比如湖北省武汉市江汉区
     */
    private String areaName;
    /**
     * 当前区的分账列表list
     */
    private List<DivisionRateDto> rates;
}
