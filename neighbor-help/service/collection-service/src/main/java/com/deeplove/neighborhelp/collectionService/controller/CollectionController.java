package com.deeplove.neighborhelp.collectionService.controller;

import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.IController.ICollectionController;
import com.deeplove.neighborhelp.collectionService.interfaces.vo.CollectionListVo;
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
     * 获取收藏
     * @return
     */
    @Override
    @GetMapping("/getCollection")
    public R<CollectionListVo> getCollection(@RequestParam long userId) {
        //TODO 认证模块获取用户id
//        long userid = 1123;
        return collectionService.getCollection(userId);
    }


    /**
     * 添加收藏
     * @param collection
     * @return
     */
    @Override
    @PostMapping("/addCollection")
    public R addCollection(@RequestBody Collection collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        return collectionService.addCollection(collection);
    }

    /**
     * 取消收藏
     * @param collection
     * @return
     */
    @Override
    @PostMapping("/cancelCollection")
    public R cancelCollection(@RequestBody Collection collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        return collectionService.cancelCollection(collection);
    }
}
