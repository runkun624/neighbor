package com.deeplove.neighborhelp.recommendService.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.recommendService.interfaces.IController.IRecommendController;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.request.RecommendWorkerDto;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;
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

    @Override
    public R<Page<WorkRecommend>> getRecommend(Integer current, Integer size) {
        Page<WorkRecommend> workRecommendPage = recommendService.bindWorkerIdAndSkill(current, size);
        return R.ok(workRecommendPage);
    }

    @Override
    public R<Boolean> addRecommend(@RequestBody RecommendWorkerDto recommendWorkerDto) {
        if (recommendService.existRecommend(recommendWorkerDto.getWorkerId())) {
            R.fail(false, "已推荐，请勿重复推荐");
        }
        if (recommendService.addRecommend(recommendWorkerDto.getWorkerId())) {
            return R.ok(true, "推荐成功");
        } else {
            return R.fail(false, "推荐失败，请稍后重试");
        }
    }

    @Override
    public R<Boolean> cancelRecommend(@RequestBody RecommendWorkerDto recommendWorkerDto) {
        //如果没有推荐，就可以不用推荐了
        if (!recommendService.existRecommend(recommendWorkerDto.getWorkerId())) {
            return R.fail(false, "已取消推荐，请勿重新取消");
        }
        if (recommendService.cancelRecommend(recommendWorkerDto.getWorkerId())) {
            return R.ok(true, "取消推荐成功");
        } else {
            return R.fail(false, "取消推荐失败，请稍后重试");
        }
    }

    @Override
    public R<Boolean> RecommendStatus(@RequestParam long workerId) {
        boolean status = recommendService.existRecommend(workerId);
        if (status) {
            return R.ok(status, "已经推荐");
        } else {
            return R.ok(status, "暂未推荐");
        }
    }
}
