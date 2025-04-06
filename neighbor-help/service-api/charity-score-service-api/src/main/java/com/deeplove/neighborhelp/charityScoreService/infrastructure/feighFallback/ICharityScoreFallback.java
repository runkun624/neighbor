package com.deeplove.neighborhelp.charityScoreService.infrastructure.feighFallback;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.charityScoreService.domain.dto.UpdateCharityScoreDTO;
import com.deeplove.neighborhelp.charityScoreService.infrastructure.feighClient.ICharityScoreClient;
import com.ruoyi.common.core.domain.R;

public class ICharityScoreFallback implements ICharityScoreClient {
    @Override
    public R<Object> updateCharityScore(UpdateCharityScoreDTO updateCharityScoreDTO) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }
}
