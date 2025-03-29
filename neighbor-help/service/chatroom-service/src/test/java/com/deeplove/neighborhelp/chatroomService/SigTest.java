package com.deeplove.neighborhelp.chatroomService;

import com.deeplove.neighborhelp.chatroomService.controller.IMUserController;
import com.deeplove.neighborhelp.chatroomService.service.IMSigService;
import com.tencentyun.TLSSigAPIv2;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest
public class SigTest {
    @Value("${IMConfig.sdkAppId}")
    private Long sdkAppId;

    @Value("${IMConfig.secretKey}")
    private String secretKey;

    @Resource
    private IMSigService imSigService;

    @Resource
    private IMUserController IMUserController;

    private static final long EXPIRE_TIME = 60*60*24*7L;

    public String gengerateUserSig(String userId){
        TLSSigAPIv2 api = new TLSSigAPIv2(sdkAppId, secretKey);
        return api.genUserSig(userId,EXPIRE_TIME);
    }

    @Test
    public void getSig(){

        IMUserController.uploadIMUser("799","","");
    }
}
