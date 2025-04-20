package com.deeplove.neighborhelp.collectionService.interfaces.IController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.request.CollectionWorkerDto;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.response.WorkerIdDetail;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/collection")
public interface ICollectionController {

    /**
     * 根据userId获取分页查询
     *
     * @return
     */
    @GetMapping("/pageByUserId")
    R<Page<WorkerIdDetail>> getCollection(@RequestParam(defaultValue = "1") Integer current,
                                          @RequestParam(defaultValue = "10") Integer size);

    /**
     * 添加收藏
     *
     * @param
     * @return
     */
    @PostMapping("/addCollection")
    R<Boolean> addCollection(@RequestBody CollectionWorkerDto collectionWorkerDto);

    /**
     * 取消收藏
     *
     * @param collectionWorkerDto
     * @return
     */
    @PostMapping("/cancelCollection")
    R<Boolean> cancelCollection(@RequestBody CollectionWorkerDto collectionWorkerDto);

    /**
     * 查看收藏状态
     *
     * @param workerId
     * @return
     */
    @GetMapping("/getCollectionStatus")
    R<Boolean> getCollectStatus(@RequestParam long workerId);

    /**
     * 获取邻工的被收藏次数
     *
     * @param workerId
     * @return
     */
    @GetMapping("/getCollectionCounts")
    R<Long> getCollectionCount(@RequestParam long workerId);
}
