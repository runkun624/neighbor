package com.deeplove.neighborhelp.divisionService.service;



import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionTransaction;

import java.util.List;

public interface IDivisionTransactionService {
    /**
     * 添加分账流水表操作
     *
     * @param divisionTransactionList
     * @param userIds
     * @return
     */
    boolean addDivisionTransactionList(List<DivisionTransaction> divisionTransactionList, List<String> userIds);
}
