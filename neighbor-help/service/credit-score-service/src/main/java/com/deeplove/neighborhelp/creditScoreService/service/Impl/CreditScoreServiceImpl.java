package com.deeplove.neighborhelp.creditScoreService.service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.creditScoreService.mapper.CreditMapper;
import com.deeplove.neighborhelp.creditScoreService.mapper.CreditTransactionMapper;
import com.deeplove.neighborhelp.creditScoreService.service.ICreditScoreService;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreRequestVo;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreResponseVo;
import com.deeplove.neighborhelp.creditscore.service.api.model.Credit;
import com.deeplove.neighborhelp.creditscore.service.api.model.CreditTransaction;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CreditScoreServiceImpl implements ICreditScoreService {

    @Resource
    private CreditMapper creditMapper;

    @Resource
    private CreditTransactionMapper creditTransactionMapper;
    @Override
    public CreditScoreResponseVo getCreditScore() {
        if(!(StpUtil.getLoginId() instanceof Long)){
            return null;
        }
        long workId = (Long) StpUtil.getLoginId();
        LambdaQueryWrapper<Credit> lambdaQueryWrapper = new LambdaQueryWrapper<Credit>().eq(Credit::getWorkerId, workId);
        Credit credit = creditMapper.selectOne(lambdaQueryWrapper);
        CreditScoreResponseVo creditScoreResponseVo = CreditScoreResponseVo.builder()
                .score(credit.getScore()).build();

        return creditScoreResponseVo;
    }

    @Override
    public Page<CreditTransaction> getTransactionsByWorkerId(Long workerId, int page, int size) {
        // 创建分页对象
        Page<CreditTransaction> creditTransactionPage = new Page<>(page, size);
        LambdaQueryWrapper<CreditTransaction> lambdaQueryWrapper = new LambdaQueryWrapper<CreditTransaction>();

        // 使用 MyBatis-Plus 提供的分页查询
        return creditTransactionMapper.selectPage(creditTransactionPage,
                lambdaQueryWrapper.eq(CreditTransaction::getWorkerId, workerId)
                .orderByDesc(CreditTransaction::getCreateTime));
    }

    @Override
    @Transactional
    public Integer updateCreditScore(CreditScoreRequestVo creditScoreRequestVo){
        if(!(StpUtil.getLoginId() instanceof Long)){
            return 0;
        }
        long workId = (Long) StpUtil.getLoginId();
        creditScoreRequestVo.setWorkerId(workId);
        LambdaQueryWrapper<Credit> lambdaQueryWrapper = new LambdaQueryWrapper<Credit>().eq(Credit::getWorkerId, workId);
        Credit credit = creditMapper.selectOne(lambdaQueryWrapper);
        credit.setScore(credit.getScore() + creditScoreRequestVo.getChangeValue());
        creditMapper.updateById(credit);
        CreditTransaction creditTransaction = CreditTransaction.builder()
                .workerId(workId)
                .orderId(creditScoreRequestVo.getOrderId())
                .changeValue(creditScoreRequestVo.getChangeValue())
                .changeType(creditScoreRequestVo.getChangeType())
                .createTime(LocalDateTime.now()).build();
        return creditTransactionMapper.insert(creditTransaction);
    }




}
