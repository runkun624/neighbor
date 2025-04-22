package com.deeplove.neighborhelp.userService.domain.service;

import com.deeplove.neighborhelp.userService.domain.constant.CodeTypeConstant;
import com.deeplove.neighborhelp.userService.domain.constant.RedisKeyConstants;
import com.deeplove.neighborhelp.userService.domain.constant.SMSParamConstants;
import com.deeplove.neighborhelp.userService.util.CaptchaUtil;
import com.deeplove.neighborhelp.userService.util.SMSUtil;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.sms.v20190711.SmsClient;
import com.tencentcloudapi.sms.v20190711.models.SendSmsRequest;
import com.tencentcloudapi.sms.v20190711.models.SendSmsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;



@Slf4j
@Service
public class SMSService {


    @Value("${tencent.sms.sms-sdk-app-id}")
    private  String SMS_SDK_APP_ID;

    @Value("${tencent.sms.sign-name}")
    private  String SIGN_NAME;
    /**
     * 登录注册时发送验证码服务的templateId
     */
    @Value("${tencent.sms.captcha-template-id}")
    private  String CAPTCHA_TEMPLATE_ID ;
    /**
     * 更新手机号时发送验证码服务的templateId
     */
    @Value("${tencent.sms.captcha-update-template-id}")
    private  String CAPTCHA_UPDATE_TEMPLATE_ID ;

    @Value("${tencent.sms.captcha-notice-template-id}")
    private  String CAPTCHA_NOTICE_TEMPLATE_ID ;

    @Autowired
    private CaptchaUtil captchaUtil;

    private final SmsClient smsClient;

    @Autowired
    private SMSUtil smsUtil;

    @Autowired
    public SMSService(SMSUtil smsUtil) {
        // 初始化SMS客户端
        this.smsClient = smsUtil.smsClient();
    }

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * tecent 发送验证码服务
     * @param phone
     * @param codeType
     * @return
     */
    public boolean captcha(String phone,String codeType) {
        // 实例化一个请求对象，根据调用的接口和实际情况，可以进一步设置请求参数
        SendSmsRequest req = new SendSmsRequest();
        // 下发手机号码，采用 E.164 标准，+[国家或地区码][手机号]
        req.setPhoneNumberSet(new String[]{"+86" + phone});
        // 短信应用ID: 短信SdkAppId在 [短信控制台] 添加应用后生成的实际SdkAppId，可前往 [短信控制台](https://console.cloud.tencent.com/smsv2/app-manage) 查看
        req.setSmsSdkAppid(SMS_SDK_APP_ID);
        // 模板 ID: 必须填写已审核通过的模板 ID，可前往 [国内短信](https://console.cloud.tencent.com/smsv2/csms-template) 或 [国际/港澳台短信](https://console.cloud.tencent.com/smsv2/isms-template) 的正文模板管理查看
        String templateId=getTemplateId(codeType);
        req.setTemplateID(templateId);
        // 短信签名内容: 使用 UTF-8 编码，必须填写已审核通过的签名；签名信息可前往 [国内短信](https://console.cloud.tencent.com/smsv2/csms-sign) 或 [国际/港澳台短信](https://console.cloud.tencent.com/smsv2/isms-sign) 的签名管理查看
        req.setSign(SIGN_NAME);
        // 模板参数: 模板参数的个数需要与 TemplateId 对应模板的变量个数保持一致，若无模板参数，则设置为空
        String[] captcha=getSMSParam(codeType);
        //将验证码存在redis里面
        String phoneVerifyKey= RedisKeyConstants.PHONE_VERIFY + phone;
        redisTemplate.opsForValue().set(phoneVerifyKey,captcha[0], 5, TimeUnit.MINUTES);

        req.setTemplateParamSet(captcha);
        // 通过 client 对象调用 SendSms 方法发起请求，注意请求方法名与请求对象是对应的，返回的 res 是一个 SendSmsResponse 类的实例，与请求对象对应
        try {
            SendSmsResponse resp = smsClient.SendSms(req);
            log.info(SendSmsResponse.toJsonString(resp));
        } catch (TencentCloudSDKException e) {
            log.error(e.getMessage());
            return false;
        }
        return true;
    }

    /**
     * 根据不同的请求类型获取TemplateId
     * @param codeType
     * @return
     */
    public String getTemplateId(String codeType){
        String templateID=null;
        switch (codeType){
            case CodeTypeConstant.LOGIN_CODE:
                templateID=CAPTCHA_TEMPLATE_ID;
                break;
            case CodeTypeConstant.UPDATE_PHONE_CODE:
                templateID=CAPTCHA_UPDATE_TEMPLATE_ID;
                break;
        }
        return templateID;
    }

    /**
     * 根据不同的请求类型获取参数
     * @param codeType
     * @return
     */
    public String[] getSMSParam(String codeType){
        List<String> captchaList =new ArrayList<>();
        captchaList.add(captchaUtil.generateCaptcha()[0]);
        switch (codeType){
            case CodeTypeConstant.LOGIN_CODE :
                captchaList.add(SMSParamConstants.LIMIT_TIME);
                break;
        }
        String[] captcha = captchaList.toArray(new String[0]);
        return captcha;

    }

    public boolean sendNotice(String phone) {
        // 实例化一个请求对象，根据调用的接口和实际情况，可以进一步设置请求参数
        SendSmsRequest req = new SendSmsRequest();
        // 下发手机号码，采用 E.164 标准，+[国家或地区码][手机号]
        req.setPhoneNumberSet(new String[]{"+86" + phone});
        // 短信应用ID: 短信SdkAppId在 [短信控制台] 添加应用后生成的实际SdkAppId，可前往 [短信控制台](https://console.cloud.tencent.com/smsv2/app-manage) 查看
        req.setSmsSdkAppid(SMS_SDK_APP_ID);
        // 模板 ID: 发送通知短信的id
        req.setTemplateID(CAPTCHA_NOTICE_TEMPLATE_ID);
        // 短信签名内容: 使用 UTF-8 编码，必须填写已审核通过的签名；签名信息可前往 [国内短信](https://console.cloud.tencent.com/smsv2/csms-sign) 或 [国际/港澳台短信](https://console.cloud.tencent.com/smsv2/isms-sign) 的签名管理查看
        req.setSign(SIGN_NAME);
        // 模板参数: 模板参数的个数需要与 TemplateId 对应模板的变量个数保持一致，若无模板参数，则设置为空
        String[] captcha={};
        req.setTemplateParamSet(captcha);
        // 通过 client 对象调用 SendSms 方法发起请求，注意请求方法名与请求对象是对应的，返回的 res 是一个 SendSmsResponse 类的实例，与请求对象对应
        try {
            SendSmsResponse resp = smsClient.SendSms(req);
            log.info(SendSmsResponse.toJsonString(resp));
        } catch (TencentCloudSDKException e) {
            log.error(e.getMessage());
            return false;
        }
        return true;
    }

}
