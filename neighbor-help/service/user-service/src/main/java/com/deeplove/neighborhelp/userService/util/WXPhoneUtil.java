package com.deeplove.neighborhelp.userService.util;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class WXPhoneUtil {
    @Value("${wechat.appid}")
    private String APPID ;

    @Value("${wechat.secret}")
    private String SECRET ;

    /**
     * 根据code从微信服务获取电话号码
     * @param code
     * @return
     */
    public  String getPhoneNumber(String code) {
        JSONObject phone;
        // 获取token
        HttpResponse response = HttpRequest.get("https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + APPID + "&secret=" + SECRET + "").execute();
        try {
            JSONObject token = JSON.parseObject(response.body());
            if (token == null) {
                log.info("获取token失败");
                return null;
            }
            String accessToken = token.getString("access_token");
            if (StringUtils.isEmpty(accessToken)) {
                log.info("获取token失败");
                return null;
            }
            //用 access_token + code 获取手机号
            JSONObject jsonCode = new JSONObject();
            jsonCode.put("code",code);
            String resPhone = HttpUtil.post("https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken, jsonCode.toString());
            log.info("token : {}", accessToken);
            JSONObject resPhoneInfo = JSON.parseObject(resPhone);
            JSONObject phoneInfo=resPhoneInfo.getJSONObject("phone_info");
            String phoneNumber = phoneInfo.get("phoneNumber").toString();
            log.info("phone JSON: {}", phoneInfo.toJSONString());

            if (phoneInfo == null) {
                log.info("获取手机号失败");
                return null;
            }
            return phoneNumber;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
