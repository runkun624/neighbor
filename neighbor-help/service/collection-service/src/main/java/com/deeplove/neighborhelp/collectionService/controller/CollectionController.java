package com.deeplove.neighborhelp.collectionService.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.IController.ICollectionController;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.request.CollectionDto;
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
    public R<Page<WorkerIdDetail>> getCollection(@RequestParam long userId,
                                                 @RequestParam(defaultValue = "1") Integer current,
                                                 @RequestParam(defaultValue = "10") Integer size) {

        Page<Collection> page = new Page<>(current, size);
        LambdaQueryWrapper<Collection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collection::getUserId, userId);
        Page<Collection> page1 = collectionService.page(page, wrapper);
        Page<WorkerIdDetail> workerIdDetailPage = collectionService.bindWorkerIdAndSkill(page1);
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
    public R addCollection(@RequestBody CollectionDto collectionDto) {
        if (collectionService.existCollection(collectionDto.getUserId(), collectionDto.getWorkerId())) {
            R.fail(false, "已收藏，请勿重复收藏");
        }
        Collection collection = new Collection();
        collection.setUserId(collectionDto.getUserId());
        collection.setWorkerId(collectionDto.getWorkerId());
        if (collectionService.save(collection)) {
            return R.ok(true, "收藏成功");
        } else {
            return R.fail(false, "收藏失败，请稍后重试");
        }
    }

    /**
     * 取消收藏
     *
     * @param collectionDto
     * @return
     */
    @Override
    @PostMapping("/cancelCollection")
    public R cancelCollection(@RequestBody CollectionDto collectionDto) {
        //如果没有收藏，就可以不用收藏了
        if (!collectionService.existCollection(collectionDto.getUserId(), collectionDto.getWorkerId())) {
            return R.fail(false, "已取消收藏，请勿重新取消");
        }
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, collectionDto.getUserId());
        queryWrapper.eq(Collection::getWorkerId, collectionDto.getWorkerId());
        if (collectionService.remove(queryWrapper)) {
            return R.ok(true, "取消收藏成功");
        } else {
            return R.fail(false, "取消收藏失败，请稍后重试");
        }
    }

    /**
     * 查看收藏状态
     *
     * @param collectionDto
     * @return
     */
    @Override
    public R<Boolean> CollectStatus(CollectionDto collectionDto) {
        boolean status = collectionService.existCollection(collectionDto.getUserId(), collectionDto.getWorkerId());
        if (status) {
            return R.ok(status, "已经收藏");
        } else {
            return R.ok(status, "暂未收藏");
        }
    }
}
