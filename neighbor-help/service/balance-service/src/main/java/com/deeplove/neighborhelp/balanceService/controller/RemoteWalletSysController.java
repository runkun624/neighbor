package com.deeplove.neighborhelp.balanceService.controller;

import com.deeplove.neighborhelp.balanceService.application.SysWalletApplication;
import com.deeplove.neighborhelp.balanceService.interfaces.feignClient.WalletSysClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RemoteWalletSysController implements WalletSysClient {

    @Autowired
    private SysWalletApplication sysWalletApplication;

    @Override
    public boolean orderTransToWallet(Long workerId, Long money) {
        return sysWalletApplication.orderTranToWallet(workerId, money);
    }
}
