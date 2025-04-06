package com.deeplove.neighborhelp.paymentService.util;


import com.github.wxpay.sdk.WXPayUtil;
import jakarta.servlet.http.HttpServletRequest;

import java.io.BufferedReader;
import java.util.Map;

/**
 * 微信支付工具类
 */
public class WxPayUtil {
    /**
     * 解析支付通知请求
     */
    public static Map<String, String> parseNotify(HttpServletRequest request) {
        try {
            // 读取请求体
            StringBuilder sb = new StringBuilder();
            String line;
            try (BufferedReader reader = request.getReader()) {
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            // 将XML转换为Map
            return WXPayUtil.xmlToMap(sb.toString());
        } catch (Exception e) {
//            log.error("解析微信支付通知异常", e);
            throw new RuntimeException("解析微信支付通知异常");
        }
    }

    /**
     * 生成随机字符串
     */
    public static String generateNonceStr() {
        return WXPayUtil.generateNonceStr();
    }

    /**
     * 生成时间戳(秒)
     */
    public static String generateTimestamp() {
        return String.valueOf(System.currentTimeMillis() / 1000);
    }
}