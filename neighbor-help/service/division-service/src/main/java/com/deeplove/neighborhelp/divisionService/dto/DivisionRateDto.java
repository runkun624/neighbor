package com.deeplove.neighborhelp.divisionService.dto;

import com.deeplove.neighborhelp.divisionService.divisionEnum.DivisionRoleTypeEnum;
import lombok.Data;

@Data
public class DivisionRateDto {
    /**
     * 分账角色类型
     */
    private DivisionRoleTypeEnum roleType;
    /**
     * 钱包id
     */
    private long walletId;
    /**
     * 比例
     */
    private double rate;
}
