package com.deeplove.neighborhelp.userService.util;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserRealProfileEditDto;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.faceid.v20180301.FaceidClient;
import com.tencentcloudapi.faceid.v20180301.models.IdCardVerificationRequest;
import com.tencentcloudapi.faceid.v20180301.models.IdCardVerificationResponse;
import com.tencentcloudapi.common.Credential;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FacialRecognitionUtil {
    @Value("${tencent.sms.secret-id}")
    private String SECRET_ID ;

    @Value("${tencent.sms.secret-key}")
    private String SECRET_KEY ;

    /**
     * tecent人联合省验证姓名和身份证
     * @param userRealProfileEditDto
     * @return
     */
    public String checkIdentityInfo(UserRealProfileEditDto userRealProfileEditDto) {
        IdCardVerificationResponse resp = new IdCardVerificationResponse();
        try {
            if (StringUtils.isBlank(userRealProfileEditDto.getRealName()) || StringUtils.isBlank(userRealProfileEditDto.getIdNumber())) {
                return null;
            }
            // 实例化一个认证对象，入参需要传入腾讯云账户 SecretId 和 SecretKey，此处还需注意密钥对的保密
            Credential cred = new Credential(SECRET_ID,SECRET_KEY);
            // 实例化一个http选项，可选的，没有特殊需求可以跳过
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("faceid.tencentcloudapi.com");
            // 实例化一个client选项，可选的，没有特殊需求可以跳过
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            // 实例化要请求产品的client对象,clientProfile是可选的
            FaceidClient client = new FaceidClient(cred, "", clientProfile);
            // 实例化一个请求对象,每个接口都会对应一个request对象
            IdCardVerificationRequest req = new IdCardVerificationRequest();
            req.setIdCard(userRealProfileEditDto.getIdNumber());
            req.setName(userRealProfileEditDto.getRealName());
            // 返回的resp是一个IdCardVerificationResponse的实例，与请求对象对应
            resp = client.IdCardVerification(req);
            // 输出json格式的字符串回包
            System.out.println(IdCardVerificationResponse.toJsonString(resp));
        } catch (TencentCloudSDKException e) {
            System.out.println(e.toString());
        }
        //返回的是0姓名和身份证号一致，返回-1姓名和身份证号不一致
        return resp.getResult();
    }

}