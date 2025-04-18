package com.deeplove.neighborhelp.balanceService.infrastructure.mq.impl;

import com.deeplove.community.common.core.constant.KafkaTopicConstant;
import com.deeplove.neighborhelp.balanceService.infrastructure.mq.IBalanceMQ;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BalanceMQImpl implements IBalanceMQ {
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final String BALANCE_NOT_ENOUGH_TOPIC = KafkaTopicConstant.BALANCE_NOT_ENOUGH_TOPIC;

    @Override
    public void sendBalanceNotEnough(Long walletId) {
        kafkaTemplate.send(BALANCE_NOT_ENOUGH_TOPIC, String.valueOf(walletId));
    }

    @Override
    public void updateCacheToDB(Long walletId) {
        kafkaTemplate.send(KafkaTopicConstant.WALLET_UPDATE_CACHE_TO_DB_TOPIC, String.valueOf(walletId));
    }
}
