package com.deeplove.neighborhelp.recommendService.controller;

import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.IController.IRecommendController;
import com.deeplove.neighborhelp.recommendService.interfaces.vo.RecommendListVo;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 推荐模块
 */
@RestController
@RequestMapping("/recommend")
public class RecommendController implements IRecommendController {
    @Autowired
    private RecommendService recommendService;

    /**
     * 获取推荐列表
     * @return
     */
    @GetMapping("/getRecommend")
    public R<RecommendListVo> getCollection(@RequestParam long userId) {
        //TODO 认证模块获取用户id
        return recommendService.getRecommend(userId);
    }

    /**
     * 添加推荐
     * @param recommend
     * @return
     */
    @Override
    public R addCollection(Recommend recommend) {
        //TODO 认证模块获取用户id
//        long userid = 1123;
//        recommend.setUserId(userid);
        if (recommendService.addRecommend(recommend)) {
            return R.ok();
        } else {
            return R.fail();
        }
    }

    /**
     * 取消推荐
     * @param collection
     * @return
     */
    @PostMapping("/cancelRecommend")
    public R cancelCollection(@RequestBody Recommend collection) {
        //TODO 认证模块获取用户id
        long userid = 1123;
        collection.setUserId(userid);
        if (recommendService.cancelRecommend(collection)) {
            return R.ok();
        } else {
            return R.fail();
        }
    }
}
