package com.deeplove.neighborhelp.recommendService.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;

public interface RecommendService extends IService<Recommend> {

    /**
     * 是否已经推荐
     *
     * @param workId
     * @return
     */
    boolean existRecommend(long workId);

    /**
     * 分页获取已推荐的邻工信息
     * @param current
     * @param size
     * @return
     */
    Page<WorkRecommend> bindWorkerIdAndSkill(int current, int size);

    /**
     * 取消推荐
     *
     * @param worderId
     * @return
     */
    boolean cancelRecommend(long worderId);
    /**
     * 添加推荐
     *
     * @param worderId
     * @return
     */
    boolean addRecommend(long worderId);

    long getRecommendCounts(long workerId);
}
