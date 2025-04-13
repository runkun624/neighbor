package com.deeplove.neighborhelp.recommendService.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.IController.IRecommendController;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.request.RecommendDto;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;


/**
 * 推荐模块
 */
@RestController
@RequestMapping("/recommend")
public class RecommendController implements IRecommendController {
    @Autowired
    private RecommendService recommendService;

    @Override
    public R<Page<WorkRecommend>> getRecommend(long userId, Integer current, Integer size) {

        Page<Recommend> page = new Page<>(current, size);
        LambdaQueryWrapper<Recommend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Recommend::getUserId, userId);
        Page<Recommend> page1 = recommendService.page(page, wrapper);

        Page<WorkRecommend> workRecommendPage = recommendService.bindWorkerIdAndSkill(page1);
        return R.ok(workRecommendPage);
    }

    @Override
    public R<Boolean> addRecommend(RecommendDto recommendDto) {
        if (recommendService.existRecommend(recommendDto.getUserId(), recommendDto.getWorkerId())) {
            R.fail(false, "已推荐，请勿重复推荐");
        }
        Recommend recommend = new Recommend();
        recommend.setUserId(recommendDto.getUserId());
        recommend.setWorkerId(recommendDto.getWorkerId());
        if (recommendService.save(recommend)) {
            return R.ok(true, "推荐成功");
        } else {
            return R.fail(false, "推荐失败，请稍后重试");
        }
    }

    @Override
    public R<Boolean> cancelRecommend(RecommendDto recommendDto) {
        //如果没有收藏，就可以不用收藏了
        if (!recommendService.existRecommend(recommendDto.getUserId(), recommendDto.getWorkerId())) {
            return R.fail(false, "已取消收藏，请勿重新取消");
        }
        LambdaQueryWrapper<Recommend> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Recommend::getUserId, recommendDto.getUserId());
        queryWrapper.eq(Recommend::getWorkerId, recommendDto.getWorkerId());
        if (recommendService.remove(queryWrapper)) {
            return R.ok(true, "取消收藏成功");
        } else {
            return R.fail(false, "取消收藏失败，请稍后重试");
        }
    }

    @Override
    public R<Boolean> RecommendStatus(RecommendDto recommendDto) {
        boolean status = recommendService.existRecommend(recommendDto.getUserId(), recommendDto.getWorkerId());
        if (status) {
            return R.ok(status, "已经收藏");
        } else {
            return R.ok(status, "暂未收藏");
        }
    }
}
