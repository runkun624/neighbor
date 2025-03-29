package com.deeplove.neighborhelp.divisionService.domain.vao;

import lombok.Data;

@Data
public class DivisionRateDto {
    /**
     * 分账角色类型
     */
    private int roleType;
    /**
     * 钱包id
     */
    private long walletId;
    /**
     * 比例
     */
    private double rate;
}
