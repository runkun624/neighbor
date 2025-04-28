package com.deeplove.neighborhelp.divisionService.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionTransaction;
import com.deeplove.neighborhelp.divisionService.mapper.DivisionTransactionMapper;
import com.deeplove.neighborhelp.divisionService.service.IDivisionTransactionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DivisionTransactionServiceImpl extends ServiceImpl<DivisionTransactionMapper, DivisionTransaction> implements IDivisionTransactionService {

    /**
     * @param divisionTransactionList
     * @return
     */
    @Override
    public boolean addDivisionTransactionList(List<DivisionTransaction> divisionTransactionList) {
        return saveBatch(divisionTransactionList);
    }


}
