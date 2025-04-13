package com.deeplove.neighborhelp.recommendService.interfaces.IController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.request.RecommendDto;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/recommend")
public interface IRecommendController {

    /**
     * 获取推荐列表
     *
     * @param userId
     * @param current
     * @param size
     * @return
     */
    @GetMapping("/pageByUserId")
    R<Page<WorkRecommend>> getRecommend(@RequestParam long userId,
                                        @RequestParam(defaultValue = "1") Integer current,
                                        @RequestParam(defaultValue = "10") Integer size);

    /**
     * 添加推荐
     *
     * @param recommendDto
     * @return
     */
    @PostMapping("/addRecommend")
    R<Boolean> addRecommend(@RequestBody RecommendDto recommendDto);

    /**
     * 取消推荐
     *
     * @param recommendDto
     * @return
     */
    @PostMapping("/cancelRecommend")
    R<Boolean> cancelRecommend(@RequestBody RecommendDto recommendDto);

    /**
     * 查看推荐状态
     *
     * @param recommendDto
     * @return
     */
    @GetMapping("/getRecommendStatus")
    R<Boolean> RecommendStatus(@RequestBody RecommendDto recommendDto);
}
