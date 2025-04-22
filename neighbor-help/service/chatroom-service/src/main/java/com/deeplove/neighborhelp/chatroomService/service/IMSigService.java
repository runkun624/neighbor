package com.deeplove.neighborhelp.chatroomService.service;

import com.deeplove.neighborhelp.chatroomService.api.vo.IMResponseVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.kafka.annotation.KafkaListener;

import static com.deeplove.community.common.core.constant.KafkaTopicConstant.ORDER_NOTIFY_TOPIC;

public interface IMSigService {

    /**
     * 生成用户签名
     *
     * @param userId 用户的唯一标识
     * @return 生成的用户签名
     */
    String generateUserSig(String userId);


    /**
     * 创建IM用户
     *
     * @param userId 用户的唯一标识
     * @param nick 用户的昵称
     * @param faceUrl 用户的头像 URL
     * @return 封装了即时通讯响应信息的通用返回对象
     */
    IMResponseVo uploadIMUser(String userId, String nick, String faceUrl);


    @KafkaListener(topics = ORDER_NOTIFY_TOPIC)
    String orderMessageNotify(String message);
}
