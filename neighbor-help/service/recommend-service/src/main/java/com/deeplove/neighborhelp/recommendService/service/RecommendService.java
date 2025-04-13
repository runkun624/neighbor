package com.deeplove.neighborhelp.recommendService.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;

public interface RecommendService extends IService<Recommend> {

    /**
     * 是否已经推荐
     *
     * @param userId
     * @param workId
     * @return
     */
    boolean existRecommend(long userId, long workId);

    Page<WorkRecommend> bindWorkerIdAndSkill(Page<Recommend> page1);
}
