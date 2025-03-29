package com.deeplove.neighborhelp.chatroomService.service.Impl;


import com.alibaba.fastjson2.JSON;
import com.deeplove.neighborhelp.chatroomService.enums.ApiUrlEnum;
import com.deeplove.neighborhelp.chatroomService.service.IMSigService;
import com.deeplove.neighborhelp.chatroomService.api.vo.IMRequestVo;
import com.deeplove.neighborhelp.chatroomService.api.vo.IMResponseVo;
import com.tencentyun.TLSSigAPIv2;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.ruoyi.common.core.domain.R;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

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


}
