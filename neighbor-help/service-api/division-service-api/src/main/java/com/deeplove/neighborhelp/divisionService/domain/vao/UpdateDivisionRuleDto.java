package com.deeplove.neighborhelp.divisionService.domain.vao;

import lombok.Data;

@Data
public class UpdateDivisionRuleDto {
    /**
     * 邻工的walletId
     */
    private long workerWalletId;
    /**
     * 区号
     */
    private long aeraCode;
    /**
     * 合伙人钱包id
     */
    private long matesWalletId;
}
