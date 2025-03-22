package com.deeplove.neighborhelp.balanceService.infrastructure.repository;

import com.deeplove.neighborhelp.balanceService.domain.IRepository.ITransactionRepository;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhelp.balanceService.infrastructure.mapper.TransactionRecordMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionRepository implements ITransactionRepository {
    @Autowired
    private TransactionRecordMapper transactionRecordMapper;

    @Override
    public void saveBatch(List<TransactionRecord> collect) {
        transactionRecordMapper.insertOrUpdate(collect);
    }

    @Override
    public List<TransactionRecord> findByUserIdAndWalletId(Long walletId) {
        return transactionRecordMapper.selectList(Wrappers.<TransactionRecord>lambdaQuery()
                .eq(TransactionRecord::getWalletId, walletId));
    }
}
