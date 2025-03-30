package com.deeplove.neighborhelp.collectionService.controller;

import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.IController.ICollectionController;
import com.deeplove.neighborhelp.collectionService.interfaces.vo.CollectionListVo;
import com.deeplove.neighborhelp.collectionService.service.CollectionService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/collection")
public class CollectionController implements ICollectionController {
    @Autowired
    private CollectionService collectionService;

    @Override
    @GetMapping("/getCollection")
    public R<CollectionListVo> getCollection() {
        //TODO 认证模块获取用户id
        long userid = 1123;
        return collectionService.getCollection(userid);
    }


    @Override
    @PostMapping("/addCollection")
    public R addCollection(@RequestBody Collection collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        return collectionService.addCollection(collection);
    }

    @Override
    @PostMapping("/cancelCollection")
    public R cancelCollection(@RequestBody Collection collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        return collectionService.cancelCollection(collection);
    }
}
