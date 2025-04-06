package com.deeplove.neighborhelp.charityScoreService.interfaces.IController;

import com.deeplove.neighborhelp.charityScoreService.domain.dto.UpdateCharityScoreDTO;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.PostMapping;

public interface ICharityScoreController {
    /**
     * 更新爱心积分
     * @param updateCharityScoreDTO
     * @return
     */
    String PUBLIC_API_PREFIX = "/charity/points";
    @PostMapping(PUBLIC_API_PREFIX)
    public R<Object> updateCharityScore(UpdateCharityScoreDTO updateCharityScoreDTO);
}