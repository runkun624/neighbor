package com.deeplove.neighborhelp.creditScoreService.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.creditScoreService.service.ICreditScoreService;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreRequestVo;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreResponseVo;
import com.deeplove.neighborhelp.creditscore.service.api.model.CreditTransaction;
import com.ruoyi.common.core.domain.R;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/credit")
public class CreditScoreController {

    @Resource
    private ICreditScoreService creditScoreService;

    @GetMapping("")
    public R<CreditScoreResponseVo> getCreditScore() {
        return R.ok(creditScoreService.getCreditScore());
    }

    @PutMapping("")
    public R<Integer> updateCreditScore(CreditScoreRequestVo creditScoreRequestVo) {
        return R.ok(creditScoreService.updateCreditScore(creditScoreRequestVo));
    }

    @PostMapping("/list")
    public R<Page<CreditTransaction>> getTransactionsByWorkerId(Long workerId, int pageNum, int pageSize){
        return R.ok(creditScoreService.getTransactionsByWorkerId(workerId,pageNum,pageSize));
    }

}
