package com.deeplove.neighborhelp.charityScoreService.controller;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.charityScoreService.domain.dto.UpdateCharityScoreDTO;
import com.deeplove.neighborhelp.charityScoreService.interfaces.IController.ICharityScoreController;
import com.deeplove.neighborhelp.charityScoreService.service.CharityScoreService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

/**
 * 爱心积分管理
 */
@RestController
public class CharityScoreController implements ICharityScoreController{
    @Autowired
    private CharityScoreService charityScoreService;

    /**
     * 更新爱心积分
     * @param updateCharityScoreDTO
     * @return
     */
    public R<Object>  updateCharityScore(UpdateCharityScoreDTO updateCharityScoreDTO){
        if(charityScoreService.updateCharityScore(updateCharityScoreDTO)==false){
            R.fail(ApiResponse.CHANGE_CHARITY_FAILED.getCode(),ApiResponse.CHANGE_CHARITY_FAILED.getMsg());
        }
        return R.ok();
    }

}
