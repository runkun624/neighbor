package com.deeplove.neighborhelp.recommendService.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.recommendService.interfaces.IController.IRecommendController;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.request.RecommendWorkerDto;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.reflect.ReflectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 推荐模块
 */
@RestController
@RequestMapping("/recommend")
public class RecommendController implements IRecommendController {

    private static Logger logger = LoggerFactory.getLogger(ReflectUtils.class);

    @Autowired
    private RecommendService recommendService;

    @Override
    public R<Page<WorkRecommend>> getRecommend(Integer current, Integer size) {
        logger.info("@@@@@@@@@@ getRecommend current:{},size:{}", current, size);
        Page<WorkRecommend> workRecommendPage = recommendService.bindWorkerIdAndSkill(current, size);
        return R.ok(workRecommendPage, "分页获取推荐信息成功");
    }

    @Override
    public R<Boolean> addRecommend(@RequestBody RecommendWorkerDto recommendWorkerDto) {
        if (recommendService.existRecommend(recommendWorkerDto.getWorkerId())) {
            logger.info("@@@@@@@@@@ 已推荐:{}，请勿重复推荐", recommendWorkerDto.getWorkerId());
            return R.fail(false, "已推荐，请勿重复推荐");
        } else if (recommendService.addRecommend(recommendWorkerDto.getWorkerId())) {
            logger.info("@@@@@@@@@@ 推荐成功:{}", recommendWorkerDto.getWorkerId());
            return R.ok(true, "推荐成功");
        } else {
            logger.error("@@@@@@@@@@ 推荐失败:{}，请稍后重试", recommendWorkerDto.getWorkerId());
            return R.fail(false, "推荐失败，请稍后重试");
        }
    }

    @Override
    public R<Boolean> cancelRecommend(@RequestBody RecommendWorkerDto recommendWorkerDto) {
        //如果没有推荐，就可以不用推荐了
        if (!recommendService.existRecommend(recommendWorkerDto.getWorkerId())) {
            logger.info("@@@@@@@@@@ 尚未推荐:{}", recommendWorkerDto.getWorkerId());
            return R.fail(false, "尚未推荐");
        } else if (recommendService.cancelRecommend(recommendWorkerDto.getWorkerId())) {
            logger.info("@@@@@@@@@@ 取消推荐成功:{}", recommendWorkerDto.getWorkerId());
            return R.ok(true, "取消推荐成功");
        } else {
            logger.error("@@@@@@@@@@ 取消推荐失败:{}", recommendWorkerDto.getWorkerId());
            return R.fail(false, "取消推荐失败，请稍后重试");
        }
    }

    @Override
    public R<Boolean> RecommendStatus(@RequestParam long workerId) {
        boolean status = recommendService.existRecommend(workerId);
        if (status) {
            logger.info("@@@@@@@@@@ 已推荐:{}", workerId);
            return R.ok(true, "已经推荐");
        } else {
            logger.info("@@@@@@@@@@ 未推荐:{}", workerId);
            return R.ok(false, "暂未推荐");
        }
    }

    /**
     * 获取邻工推荐次数
     *
     * @param workerId
     * @return
     */
    @Override
    public R<Long> GetRecommendCounts(long workerId) {
        long count = recommendService.getRecommendCounts(workerId);
        logger.info("@@@@@@@@@@ {} 被推荐次数：{}", workerId, count);
        return R.ok(count, "获取推荐次数成功");
    }
}
