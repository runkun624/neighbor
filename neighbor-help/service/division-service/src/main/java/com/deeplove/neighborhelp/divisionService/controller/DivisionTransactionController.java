package com.deeplove.neighborhelp.divisionService.controller;

import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import com.deeplove.neighborhelp.divisionService.interfaces.IController.IDivisionTransactionController;
import com.deeplove.neighborhelp.divisionService.service.IDivisionTransactionService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DivisionTransactionController implements IDivisionTransactionController {

    @Autowired
    private IDivisionTransactionService divisionTransactionService;

    /**
     * 执行分账（订单完成之后请求）
     *
     * @param divisionDto
     * @return
     */
    @Override
    public R<Boolean> division(DivisionDto divisionDto) {

        divisionTransactionService.addDivisionTransactionList(divisionDto);
        //TODO 给邻工加钱，给用户减钱
        boolean addStatus = true;
        return R.ok(addStatus);
    }
}
