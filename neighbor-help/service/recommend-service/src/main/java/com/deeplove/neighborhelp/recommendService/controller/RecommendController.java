package com.deeplove.neighborhelp.recommendService.controller;

import com.deeplove.neighborhelp.recommendService.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import com.ruoyi.common.core.web.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recommend")
public class RecommendController extends BaseController {
    @Autowired
    private RecommendService collectionService;

    @GetMapping("/getRecommend")
    public List<Recommend> getCollection() {
        //TODO 认证模块获取用户id
        long userid = 1123;
        return collectionService.getRecommend(userid);
    }


    @PostMapping("/addRecommend")
    public boolean addCollection(@RequestBody Recommend collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        return collectionService.addRecommend(collection);
    }

    @PostMapping("/cancelRecommend")
    public boolean cancelCollection(@RequestBody Recommend collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        return collectionService.cancelRecommend(collection);
    }
}
