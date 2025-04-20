package com.deeplove.neighborhelp.charityScoreService.infrastructure.feighClient;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.community.common.core.feign.FeignTokenInterceptor;
import com.deeplove.neighborhelp.charityScoreService.infrastructure.feighFallback.ICharityScoreFallback;
import com.deeplove.neighborhelp.charityScoreService.interfaces.IController.ICharityScoreController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        contextId = "RemoteCharityScoreService",value = ServiceNameConstants.ACTIVITY_SCORE_SERVICE,
        fallback = ICharityScoreFallback.class,
        configuration = FeignTokenInterceptor.class
)
public  interface ICharityScoreClient extends ICharityScoreController {
}
