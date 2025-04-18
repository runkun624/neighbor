package com.deeplove.neighborhelp.balanceService.infrastructure.mq;

public interface IBalanceMQ {
    /**
     * 余额不足（库存消耗完毕了）
     */
    void sendBalanceNotEnough(Long walletId);

    /**
     * 新增缓存定时任务
     */
    void updateCacheToDB(Long walletId);
}

