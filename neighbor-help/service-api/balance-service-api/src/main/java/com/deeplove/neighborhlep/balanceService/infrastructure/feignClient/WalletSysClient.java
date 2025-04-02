package com.deeplove.neighborhlep.balanceService.infrastructure.feignClient;

import com.deeplove.neighborhlep.balanceService.interfaces.IController.IWalletSysController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient
public interface WalletSysClient extends IWalletSysController {
}
