package com.deeplove.neighborhelp.recommendService.controller;

import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.IController.IRecommendController;
import com.deeplove.neighborhelp.recommendService.interfaces.vo.RecommendListVo;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 收藏模块控制类
 */
@RestController
@RequestMapping("/recommend")
public class RecommendController implements IRecommendController {
    @Autowired
    private RecommendService collectionService;

    /**
     * 获取收藏列表
     * @return
     */
    @GetMapping("/getRecommend")
    public R<RecommendListVo> getCollection() {
        //TODO 认证模块获取用户id
        long userid = 1123;
        return collectionService.getRecommend(userid);
    }

    /**
     * 添加收藏
     * @param collection
     * @return
     */
    @Override
    public R addCollection(Recommend collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        if (collectionService.addRecommend(collection)) {
            return R.ok();
        } else {
            return R.fail();
        }
    }

    /**
     * 取消抽藏
     * @param collection
     * @return
     */
    @PostMapping("/cancelRecommend")
    public R cancelCollection(@RequestBody Recommend collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        if (collectionService.cancelRecommend(collection)) {
            return R.ok();
        } else {
            return R.fail();
        }
    }
}
