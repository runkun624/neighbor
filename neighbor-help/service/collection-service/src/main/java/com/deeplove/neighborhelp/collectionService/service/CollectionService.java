package com.deeplove.neighborhelp.collectionService.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.response.WorkerIdDetail;


public interface CollectionService extends IService<Collection> {

    /**
     * 根据用户id和邻工id查看是否存在记录
     * @param workerId
     * @return
     */
    boolean existCollection(long workerId);

    /**
     * 将分页获取的结果与技能名称进行绑定
     * @param page1
     * @return
     */
    Page<WorkerIdDetail> bindWorkerIdAndSkill(Page<Collection> page1);

    /**
     * 添加收藏
     * @param worderId
     * @return
     */
    boolean addCollection(long worderId);

    /**
     * 取消收藏
     * @param worderId
     * @return
     */
    boolean cancelCollection(long worderId);
}
