package com.deeplove.neighborhelp.balanceService.interfaces.feignClient;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.community.common.core.feign.FeignTokenInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        contextId = "balanceService", value = ServiceNameConstants.BALANCE_SERVICE,
        configuration = FeignTokenInterceptor.class
)
public interface WalletSysClient{

    String PUBLIC_API_PREFIX = "/wallet/sys";
    /**
     * 订单完成后增加钱包余额
     */
    @GetMapping(PUBLIC_API_PREFIX + "/orderTransToWallet")
    boolean orderTransToWallet(@RequestParam Long workerId, @RequestParam Long money);
}
