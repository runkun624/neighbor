package com.deeplove.neighborhelp.collectionService.interfaces.IController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.request.CollectionDto;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.response.WorkerIdDetail;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/collection")
public interface ICollectionController {

    @GetMapping("/pageByUserId")
    R<Page<WorkerIdDetail>> getCollection(@RequestParam long userId,
                                       @RequestParam(defaultValue = "1") Integer current,
                                       @RequestParam(defaultValue = "10") Integer size);

    @PostMapping("/addCollection")
    R<Boolean> addCollection(@RequestBody CollectionDto collectionDto);

    @PostMapping("/cancelCollection")
    R<Boolean> cancelCollection(@RequestBody CollectionDto collectionDto);

    /**
     * 查看收藏状态
     *
     * @param collectionDto
     * @return
     */
    @GetMapping("/getCollectionStatus")
    R<Boolean> CollectStatus(@RequestBody CollectionDto collectionDto);
}
