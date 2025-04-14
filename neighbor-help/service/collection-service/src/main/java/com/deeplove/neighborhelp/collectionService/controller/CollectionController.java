package com.deeplove.neighborhelp.collectionService.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.collectionService.interfaces.IController.ICollectionController;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.request.CollectionWorkerDto;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.response.WorkerIdDetail;
import com.deeplove.neighborhelp.collectionService.service.CollectionService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏模块
 */
@RestController
@RequestMapping("/collection")
public class CollectionController implements ICollectionController {

    @Autowired
    private CollectionService collectionService;


    /**
     * 根据userId获取分页查询
     *
     * @return
     */
    @Override
    @GetMapping("/pageByUserId")
    public R<Page<WorkerIdDetail>> getCollection(@RequestParam(defaultValue = "1") Integer current,
                                                 @RequestParam(defaultValue = "10") Integer size) {
        Page<WorkerIdDetail> workerIdDetailPage = collectionService.getWorkerIdDetails(current, size);
        return R.ok(workerIdDetailPage);
    }


    /**
     * 添加收藏
     *
     * @param
     * @return
     */
    @Override
    @PostMapping("/addCollection")
    public R<Boolean> addCollection(@RequestBody CollectionWorkerDto collectionWorkerDto) {
        if (collectionService.existCollection(collectionWorkerDto.getWorkerId())) {
            return R.fail(false, "已收藏，请勿重复收藏");
        }
        if (collectionService.addCollection(collectionWorkerDto.getWorkerId())) {
            return R.ok(true, "收藏成功");
        } else {
            return R.fail(false, "收藏失败，请稍后重试");
        }
    }

    /**
     * 取消收藏
     *
     * @param collectionWorkerDto
     * @return
     */
    @Override
    @PostMapping("/cancelCollection")
    public R<Boolean> cancelCollection(@RequestBody CollectionWorkerDto collectionWorkerDto) {
        //如果没有收藏，就可以不用收藏了
        if (!collectionService.existCollection(collectionWorkerDto.getWorkerId())) {
            return R.fail(false, "已取消收藏，请勿重新取消");
        }
        if (collectionService.cancelCollection(collectionWorkerDto.getWorkerId())) {
            return R.ok(true, "取消收藏成功");
        } else {
            return R.fail(false, "取消收藏失败，请稍后重试");
        }
    }

    /**
     * 查看收藏状态
     *
     * @param workerId
     * @return
     */
    @Override
    public R<Boolean> getCollectStatus(@RequestParam Long workerId) {
        boolean status = collectionService.existCollection(workerId);
        if (status) {
            return R.ok(true, "已经收藏");
        } else {
            return R.ok(false, "暂未收藏");
        }
    }
}
