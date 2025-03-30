package com.deeplove.neighborhelp.creditScoreService.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreRequestVo;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreResponseVo;
import com.deeplove.neighborhelp.creditscore.service.api.model.CreditTransaction;
import org.springframework.transaction.annotation.Transactional;

public interface ICreditScoreService {

    CreditScoreResponseVo getCreditScore();


    Page<CreditTransaction> getTransactionsByWorkerId(Long workerId, int page, int size);

    @Transactional
    Integer updateCreditScore(CreditScoreRequestVo creditScoreRequestVo);
}
