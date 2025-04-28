package com.deeplove.neighborhelp.divisionService.interfaces.IController;

import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/division")
public interface IDivisionTransactionController {
    /**
     * 执行分账（订单完成之后请求）
     *
     * @param divisionDto
     * @return
     */
    @PostMapping("")
    R<Boolean> division(@RequestBody DivisionDto divisionDto);
}
