package com.deeplove.neighborhelp.paymentService.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.Base64Utils;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class WechatPaySignature {

    private static final String ALGORITHM = "SHA256withRSA";
    private static final String SIGN_TYPE = "WECHATPAY2-SHA256-RSA2048";
    private static final String SYMMETRIC_ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;

    /**
     * 生成签名
     */
    public static String sign(String method, String url, String body, String mchId, String serialNo, PrivateKey privateKey) throws Exception {
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = generateNonceStr();
        String message = buildMessage(method, url, timestamp, nonceStr, body);
        String signature = sign(message.getBytes(StandardCharsets.UTF_8), privateKey);

        return String.format("%s mchid=\"%s\",nonce_str=\"%s\",timestamp=\"%s\",serial_no=\"%s\",signature=\"%s\"",
                SIGN_TYPE, mchId, nonceStr, timestamp, serialNo, signature);
    }

    private static String buildMessage(String method, String url, String timestamp, String nonceStr, String body) {
        return method + "\n" +
                url + "\n" +
                timestamp + "\n" +
                nonceStr + "\n" +
                (body == null ? "" : body) + "\n";
    }

    public static String sign(byte[] message, PrivateKey privateKey) throws Exception {
        Signature sign = Signature.getInstance(ALGORITHM);
        sign.initSign(privateKey);
        sign.update(message);
        return Base64Utils.encodeToString(sign.sign());
    }

    /**
     * 验证签名
     */
    public static boolean verify(String serialNumber, byte[] message, String signature, X509Certificate certificate) throws Exception {
        Signature sign = Signature.getInstance(ALGORITHM);
        sign.initVerify(certificate);
        sign.update(message);
        return sign.verify(Base64Utils.decodeFromString(signature));
    }

    /**
     * 生成随机字符串
     */
    public static String generateNonceStr() {
        return UUID.randomUUID().toString().replaceAll("-", "").substring(0, 32);
    }

    /**
     * 解密回调数据
     */
    public static String decryptFromResource(String resource, String apiV3Key) throws Exception {
        JsonNode node = new ObjectMapper().readTree(resource);
        String ciphertext = node.get("ciphertext").asText();
        String associatedData = node.get("associated_data").asText();
        String nonce = node.get("nonce").asText();
        return decryptToString(apiV3Key.getBytes(StandardCharsets.UTF_8),
                Base64Utils.decodeFromString(nonce),
                Base64Utils.decodeFromString(associatedData),
                Base64Utils.decodeFromString(ciphertext));
    }

    private static String decryptToString(byte[] apiV3Key, byte[] nonce, byte[] associatedData, byte[] ciphertext) throws Exception {
        SecretKeySpec key = new SecretKeySpec(apiV3Key, "AES");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);

        Cipher cipher = Cipher.getInstance(SYMMETRIC_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        cipher.updateAAD(associatedData);

        return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
    }

    /**
     * 加载商户私钥
     */
    public static PrivateKey loadPrivateKey(InputStream inputStream, String mchId) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(inputStream, mchId.toCharArray());
        return (PrivateKey) keyStore.getKey(mchId, mchId.toCharArray());
    }

    /**
     * 获取证书序列号
     */
    public static String getSerialNumber(X509Certificate certificate) {
        return certificate.getSerialNumber().toString(16).toUpperCase();
    }
}