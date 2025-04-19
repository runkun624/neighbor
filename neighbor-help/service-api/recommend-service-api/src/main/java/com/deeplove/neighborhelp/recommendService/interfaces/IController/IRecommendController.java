package com.deeplove.neighborhelp.recommendService.interfaces.IController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.request.RecommendWorkerDto;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/recommend")
public interface IRecommendController {

    /**
     * 获取推荐列表
     *
     * @param current
     * @param size
     * @return
     */
    @GetMapping("/pageByUserId")
    R<Page<WorkRecommend>> getRecommend(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size);

    /**
     * 添加推荐
     *
     * @param recommendWorkerDto
     * @return
     */
    @PostMapping("/addRecommend")
    R<Boolean> addRecommend(@RequestBody RecommendWorkerDto recommendWorkerDto);

    /**
     * 取消推荐
     *
     * @param recommendWorkerDto
     * @return
     */
    @PostMapping("/cancelRecommend")
    R<Boolean> cancelRecommend(@RequestBody RecommendWorkerDto recommendWorkerDto);

    /**
     * 查看推荐状态
     *
     * @param workerId
     * @return
     */
    @GetMapping("/getRecommendStatus")
    R<Boolean> RecommendStatus(@RequestParam long workerId);

    /**
     * 获取邻工推荐次数
     *
     * @param workerId
     * @return
     */
    @GetMapping("/getRecommendCounts")
    R<Long> GetRecommendCounts(@RequestParam long workerId);
}
