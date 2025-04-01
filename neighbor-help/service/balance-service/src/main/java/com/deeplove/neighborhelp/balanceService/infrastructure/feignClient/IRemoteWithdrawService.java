package com.deeplove.neighborhelp.balanceService.infrastructure.feignClient;

public interface IRemoteWithdrawService {
    boolean withdraw(Long userId, Long money);
}
