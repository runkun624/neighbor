package com.deeplove.neighborhelp.collectionService.controller;

import com.deeplove.neighborhelp.collectionService.entity.Collection;
import com.deeplove.neighborhelp.collectionService.service.CollectionService;
import com.ruoyi.common.core.web.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/collection")
public class CollectionController extends BaseController {
    @Autowired
    private CollectionService collectionService;

    @GetMapping("/getCollection")
    public List<Collection> getCollection() {
        //TODO 认证模块获取用户id
        long userid = 1123;
        return collectionService.getCollection(userid);
    }


    @PostMapping("/addCollection")
    public boolean addCollection(@RequestBody Collection collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        return collectionService.addCollection(collection);
    }

    @PostMapping("/cancelCollection")
    public boolean cancelCollection(@RequestBody Collection collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        return collectionService.cancelCollection(collection);
    }
}
