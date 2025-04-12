package com.deeplove.neighborhelp.recommendService.interfaces.IController;

import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.vo.RecommendListVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recommend")
public interface IRecommendController {

    @GetMapping("/getRecommend")
    R<RecommendListVo> getCollection(@RequestParam long userId);


    @PostMapping("/addRecommend")
    R addCollection(@RequestBody Recommend collection);

    @PostMapping("/cancelRecommend")
    R cancelCollection(@RequestBody Recommend collection);
}
