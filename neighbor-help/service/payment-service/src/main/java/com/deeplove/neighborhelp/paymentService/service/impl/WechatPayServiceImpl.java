package com.deeplove.neighborhelp.paymentService.service.impl;

import com.deeplove.neighborhelp.paymentService.config.WechatPayProperties;
import com.deeplove.neighborhelp.paymentService.dto.entity.*;
import com.deeplove.neighborhelp.paymentService.service.WechatPayService;
import com.deeplove.neighborhelp.paymentService.util.WechatPaySignature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WechatPayServiceImpl implements WechatPayService {

    private final WechatPayProperties properties;
    private final ObjectMapper objectMapper;

    private PrivateKey privateKey;
    private String serialNo;

    @PostConstruct
    public void init() throws Exception {
        ClassPathResource resource = new ClassPathResource(properties.getCertPath());
        this.privateKey = WechatPaySignature.loadPrivateKey(resource.getInputStream(), properties.getMchId());

        // 从证书中获取序列号
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        X509Certificate cert = (X509Certificate) cf.generateCertificate(resource.getInputStream());
        this.serialNo = WechatPaySignature.getSerialNumber(cert);
    }

    @Override
    public Map<String, String> jsapiPay(WechatPayUnifiedOrderRequest request) throws Exception {
        String url = properties.getDomain() + "/v3/pay/transactions/jsapi";

        // 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("appid", properties.getAppId());
        body.put("mchid", properties.getMchId());
        body.put("description", request.getDescription());
        body.put("out_trade_no", request.getOutTradeNo());
        body.put("time_expire", formatTime(request.getTimeExpire()));
        body.put("attach", request.getAttach());
        body.put("notify_url", properties.getNotifyUrl());

        Map<String, String> amount = new HashMap<>();
        amount.put("total", String.valueOf(request.getTotal()));
        amount.put("currency", "CNY");
        body.put("amount", amount);

        Map<String, String> payer = new HashMap<>();
        payer.put("openid", request.getOpenid());
        body.put("payer", payer);

        String bodyJson = objectMapper.writeValueAsString(body);

        // 发送请求
        String response = sendRequest("POST", url, bodyJson);
        JsonNode node = objectMapper.readTree(response);

        // 构建前端调起支付参数
        Map<String, String> result = new HashMap<>();
        result.put("appId", properties.getAppId());
        result.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        result.put("nonceStr", WechatPaySignature.generateNonceStr());
        result.put("package", "prepay_id=" + node.get("prepay_id").asText());
        result.put("signType", "RSA");

        // 计算签名
        String signMessage = buildJsapiSignMessage(result);
        String paySign = WechatPaySignature.sign(signMessage.getBytes(StandardCharsets.UTF_8), privateKey);
        result.put("paySign", paySign);

        return result;
    }

    private String buildJsapiSignMessage(Map<String, String> params) {
        return params.get("appId") + "\n" +
                params.get("timeStamp") + "\n" +
                params.get("nonceStr") + "\n" +
                params.get("package") + "\n";
    }

    @Override
    public WechatPayCallbackResult handleCallback(String notifyData) throws Exception {
        // 解密回调数据
        String decryptedData = WechatPaySignature.decryptFromResource(notifyData, properties.getApiV3Key());
        WechatPayCallbackResult result = objectMapper.readValue(decryptedData, WechatPayCallbackResult.class);

        // 验证签名 TODO: 需要实现签名验证逻辑

        // 处理业务逻辑
        if ("SUCCESS".equals(result.getTradeState())) {
            // 支付成功，处理订单
        }

        return result;
    }

    @Override
    public WechatPayOrderQueryResult queryOrder(String outTradeNo) throws Exception {
        String url = String.format("%s/v3/pay/transactions/out-trade-no/%s?mchid=%s",
                properties.getDomain(), outTradeNo, properties.getMchId());

        String response = sendRequest("GET", url, null);
        return objectMapper.readValue(response, WechatPayOrderQueryResult.class);
    }

    @Override
    public void closeOrder(String outTradeNo) throws Exception {
        String url = String.format("%s/v3/pay/transactions/out-trade-no/%s/close",
                properties.getDomain(), outTradeNo);

        Map<String, String> body = new HashMap<>();
        body.put("mchid", properties.getMchId());

        sendRequest("POST", url, objectMapper.writeValueAsString(body));
    }

    @Override
    public WechatPayRefundResult refund(WechatPayRefundRequest request) throws Exception {
        String url = properties.getDomain() + "/v3/refund/domestic/refunds";

        Map<String, Object> body = new HashMap<>();
        body.put("out_trade_no", request.getOutTradeNo());
        body.put("out_refund_no", request.getOutRefundNo());
        body.put("reason", request.getReason());
        body.put("notify_url", properties.getNotifyUrl());

        Map<String, String> amount = new HashMap<>();
        amount.put("refund", String.valueOf(request.getRefund()));
        amount.put("total", String.valueOf(request.getTotal()));
        amount.put("currency", "CNY");
        body.put("amount", amount);

        String response = sendRequest("POST", url, objectMapper.writeValueAsString(body));
        return objectMapper.readValue(response, WechatPayRefundResult.class);
    }

    private String sendRequest(String method, String url, String body) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);

        // 添加签名头
        String auth = WechatPaySignature.sign(method, url, body, properties.getMchId(), serialNo, privateKey);
        httpPost.addHeader("Authorization", auth);
        httpPost.addHeader("Accept", "application/json");
        httpPost.addHeader("Content-Type", "application/json");
        httpPost.addHeader("User-Agent", "WechatPay-SpringBoot/1.0");

        if (body != null) {
            httpPost.setEntity(new StringEntity(body, StandardCharsets.UTF_8));
        }

        CloseableHttpResponse response = httpClient.execute(httpPost);
        try {
            HttpEntity entity = response.getEntity();
            String responseBody = EntityUtils.toString(entity, StandardCharsets.UTF_8);
            EntityUtils.consume(entity);

            if (response.getStatusLine().getStatusCode() != 200) {
                throw new RuntimeException("微信支付请求失败: " + responseBody);
            }

            return responseBody;
        } finally {
            response.close();
            httpClient.close();
        }
    }

    private String formatTime(Date date) {
        if (date == null) return null;
        return DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(date.getTime()));
    }
}