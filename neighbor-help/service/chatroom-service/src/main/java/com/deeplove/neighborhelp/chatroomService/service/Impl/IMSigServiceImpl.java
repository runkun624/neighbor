package com.deeplove.neighborhelp.chatroomService.service.Impl;


import com.alibaba.fastjson2.JSON;
import com.deeplove.neighborhelp.chatroomService.api.vo.MsgBody;
import com.deeplove.neighborhelp.chatroomService.api.vo.MsgContent;
import com.deeplove.neighborhelp.chatroomService.api.vo.MsgNotifyVo;
import com.deeplove.neighborhelp.chatroomService.api.vo.OrderEventVo;
import com.deeplove.neighborhelp.chatroomService.enums.ApiUrlEnum;
import com.deeplove.neighborhelp.chatroomService.service.IMSigService;
import com.deeplove.neighborhelp.chatroomService.api.vo.IMRequestVo;
import com.deeplove.neighborhelp.chatroomService.api.vo.IMResponseVo;


import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.tencentyun.TLSSigAPIv2;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static com.deeplove.community.common.core.constant.KafkaTopicConstant.ORDER_NOTIFY_TOPIC;

@Service
public class IMSigServiceImpl implements IMSigService {


    @Value("${IMConfig.sdkAppId}")
    private Long sdkAppId;

    @Getter
    @Value("${IMConfig.secretKey}")
    private String secretKey;


    @Value("${IMConfig.expire}")
    private String expire;

    @Getter
    @Value ("${IMConfig.identifier}")
    private String identifier;

    @Autowired
    private IUserClient remoteUserClient;

    private static String OrderMessageNotifier = "10000";


    public String getSdkAppId() {
        return sdkAppId.toString();
    }
    @Override
    public String generateUserSig(String userId){
        TLSSigAPIv2 api = new TLSSigAPIv2(sdkAppId, secretKey.toString());
        return api.genUserSig(userId,Long.parseLong(expire));

    }
    @Override
    public IMResponseVo uploadIMUser(String userId,String nick,String faceUrl){
        Random random = new Random();
        // 生成请求URL
        Map<String, String> params = new LinkedHashMap<>();
        params.put("sdkappid", this.getSdkAppId());
        params.put("identifier", this.getIdentifier());
        params.put("usersig", this.generateUserSig(this.getIdentifier()));
        params.put("random", String.valueOf(Integer.toUnsignedLong(random.nextInt())));
        params.put("contenttype", "json");
        String region = "china";
        String url = ApiUrlEnum.ACCOUNT_IMPORT.getUrl(region, params);

        // 构造请求体
        IMRequestVo requestBody = IMRequestVo.builder()
                .UserID(userId)
                .Nick(nick)
                .FaceUrl(faceUrl)
                .build();
        String jsonBody = JSON.toJSONString(requestBody);
        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(jsonBody, headers);

        // 发送请求
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response;
        try {
            response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
        } catch (Exception e) {
            //log.info(“请求IM服务失败”)
            return null;
        }
        //解析返回结果
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            IMResponseVo responseVo = JSON.parseObject(response.getBody(), IMResponseVo.class);
            return responseVo;
        }
        return null;
    }


    @KafkaListener(topics = ORDER_NOTIFY_TOPIC)
    public String orderMessageNotify(String message) {
        OrderEventVo vo = JSON.parseObject(message, OrderEventVo.class);
//        log.info("收到事件：" + vo.getEvent_type() + "，订单ID：" + vo.getOrderId());

        String toAccount = String.valueOf(vo.getUserId());
        String msgText = String.format(
                "您的订单 %d 状态已变更，变更类型：%s，请及时查看",
                vo.getOrderId(), vo.getEvent_type()
        );

        Random random = new Random();
        // 生成请求URL
        Map<String, String> params = new LinkedHashMap<>();
        params.put("sdkappid", this.getSdkAppId());
        params.put("identifier", this.getIdentifier());
        params.put("usersig", this.generateUserSig(this.getIdentifier()));
        params.put("random", String.valueOf(Integer.toUnsignedLong(random.nextInt())));
        params.put("contenttype", "json");
        String region = "china";
        String url = ApiUrlEnum.ORDER_STATUS_MESSAGE.getUrl(region, params);


        // 生成请求体
        MsgContent msgContent = new MsgContent(msgText);
        MsgBody msgBody = MsgBody.builder()
                .msgType("TIMTextElem")
                .msgContent(msgContent)
                .build();
        List<MsgBody> msgBodyList = new ArrayList<>();
        msgBodyList.add(msgBody);
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("SyncOtherMachine", 2);
        requestBody.put("To_Account", toAccount);
        requestBody.put("MsgRandom", Integer.toUnsignedLong(random.nextInt()));
        requestBody.put("SupportMessageExtension", 0);
        requestBody.put("MsgBody", msgBodyList);
        requestBody.put("CloudCustomData", msgText);
        requestBody.put("From_Account",OrderMessageNotifier);

        String jsonBody = JSON.toJSONString(requestBody);


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(jsonBody, headers);

        // 发送请求
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response;
        try {
            response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
        } catch (Exception e) {
            //log.info(“请求IM服务失败”)
            return "请求IM服务失败";
        }
        //解析返回结果
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            MsgNotifyVo msgNotifyVo = JSON.parseObject(response.getBody(),  MsgNotifyVo.class);
            if (msgNotifyVo.getActionStatus().equals("OK")){
                remoteUserClient.sendNoticeSMS(vo.getUserId());
                return JSON.toJSONString(msgNotifyVo);
            }else {
                return JSON.toJSONString(msgNotifyVo);
            }
        }else {
            return "请求IM发送订单通知异常";
        }

    }


}
