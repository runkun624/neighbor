package com.deeplove.neighborhelp.creditScoreService.service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.creditScoreService.service.ICreditScoreService;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreResponseVo;
import com.ruoyi.common.core.domain.R;

public class CreditScoreServiceImpl implements ICreditScoreService {

    public CreditScoreResponseVo getCreditScore() {
        if(!(StpUtil.getLoginId() instanceof Long)){
            return null;
        }
        return null;
    }


}
