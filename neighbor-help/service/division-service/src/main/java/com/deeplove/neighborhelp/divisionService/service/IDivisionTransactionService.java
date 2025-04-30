package com.deeplove.neighborhelp.divisionService.service;

import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;

public interface IDivisionTransactionService {

    /**
     * 添加分账流水
     *
     * @param divisionDto
     * @return
     */
    boolean addDivisionTransactionList(DivisionDto divisionDto);
}
