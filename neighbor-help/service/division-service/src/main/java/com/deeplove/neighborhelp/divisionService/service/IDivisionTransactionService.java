package com.deeplove.neighborhelp.divisionService.service;

import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionTransaction;

import java.util.List;

public interface IDivisionTransactionService {

    /**
     * 添加分账流水
     *
     * @param divisionTransactionList
     * @return
     */
    boolean addDivisionTransactionList(List<DivisionTransaction> divisionTransactionList);
}
