package com.deeplove.neighborhelp.divisionService.service;


import com.deeplove.neighborhelp.divisionService.entity.DivisionTransaction;

import java.util.List;

public interface IDivisionTransactionService {
    boolean addDivisionTransactionList(List<DivisionTransaction> divisionTransactionList, List<String> userIds);
}
