package com.deeplove.neighborhelp.recommendService.service;


import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.vo.RecommendListVo;
import com.ruoyi.common.core.domain.R;

import java.util.List;

public interface RecommendService {

    R<RecommendListVo> getRecommend(long userId);

    boolean addRecommend(Recommend collection);

    boolean cancelRecommend(Recommend collection);
}
