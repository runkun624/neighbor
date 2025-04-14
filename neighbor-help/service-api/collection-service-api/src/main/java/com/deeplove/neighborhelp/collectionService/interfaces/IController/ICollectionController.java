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
    R<Page<WorkerIdDetail>> getCollection(@RequestParam(defaultValue = "1") Integer current,
                                          @RequestParam(defaultValue = "10") Integer size);

    @PostMapping("/addCollection")
    R<Boolean> addCollection(@RequestBody  long worderId);

    @PostMapping("/cancelCollection")
    R<Boolean> cancelCollection(@RequestBody long worderId);

    /**
     * 查看收藏状态
     *
     * @param worderId
     * @return
     */
    @GetMapping("/getCollectionStatus")
    R<Boolean> CollectStatus(@RequestBody long worderId);
}
