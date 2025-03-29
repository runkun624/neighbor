package com.deeplove.neighborhelp.divisionService.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.divisionService.domain.entity.DivisionTransaction;
import com.deeplove.neighborhelp.divisionService.mapper.DivisionTransactionMapper;
import com.deeplove.neighborhelp.divisionService.service.IDivisionTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DivisionTransactionServiceImpl extends ServiceImpl<DivisionTransactionMapper, DivisionTransaction> implements IDivisionTransactionService {

    @Autowired
    private DivisionTransactionMapper divisionTransactionMapper;

    /**
     * @param divisionTransactionList
     * @param userIds
     * @return
     */
    @Transactional
    @Override
    public boolean addDivisionTransactionList(List<DivisionTransaction> divisionTransactionList, List<String> userIds) {
        saveBatch(divisionTransactionList);
        ////TODO 请求转账用户钱减，但是邻工钱加操作；
        // 发送请求
//        boolean isRequestSuccess = someOtherService.sendRequest();
        boolean isRequestSuccess = true;
        if (!isRequestSuccess) {
            throw new RuntimeException("请求失败，事务回滚"); // 抛出异常触发回滚
        }
        return true;
    }

}
