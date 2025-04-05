package com.deeplove.neighborhelp.balanceService.infrastructure.mq;

public interface IBalanceKafkaOut {
    /**
     * 余额不足（库存消耗完毕了）
     */
    void sendBalanceNotEnough(String topic, String key, String value);

    /**
     * 新增缓存定时任务
     */
    void sendAddCacheTask(String topic, String key, String value);
}
