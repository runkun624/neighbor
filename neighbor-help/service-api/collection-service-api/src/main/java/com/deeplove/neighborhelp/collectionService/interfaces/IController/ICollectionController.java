package com.deeplove.neighborhelp.collectionService.interfaces.IController;

import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.vo.CollectionListVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/collection")
public interface ICollectionController {

    @GetMapping("/getCollection")
    R<CollectionListVo> getCollection(@RequestParam long userId);

    @PostMapping("/addCollection")
    R addCollection(@RequestBody Collection collection);

    @PostMapping("/cancelCollection")
    R cancelCollection(@RequestBody Collection collection);
}
