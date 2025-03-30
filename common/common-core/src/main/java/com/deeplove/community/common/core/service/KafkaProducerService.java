package com.deeplove.community.common.core.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * @Author wangxinran1
 * @Date 2025/3/29 17:14
 **/
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    // 声明为 final，确保依赖不可变
    private final KafkaTemplate<String, String> kafkaTemplate;

    /**
     * kafka发送消息
     *
     * @param topic
     * @param message
     */
    public void send(String topic, String message) {
        kafkaTemplate.send(topic, message);
    }
}
