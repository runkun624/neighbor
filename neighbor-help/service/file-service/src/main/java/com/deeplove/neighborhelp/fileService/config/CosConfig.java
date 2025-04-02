package com.deeplove.neighborhelp.fileService.config;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.region.Region;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CosConfig {

    @Value("${tencent.cos.bucket-name}")
    private String bucketName;
    @Value("${tencent.cos.secret-id}")
    private String secretId;

    @Value("${tencent.cos.secret-key}")
    private String secretKey;

    @Value("${tencent.cos.region}")
    private String region;

    @Bean
    public COSClient cosClient() {
        // 1. 初始化用户身份信息（secretId, secretKey）。
        BasicCOSCredentials cred = new BasicCOSCredentials(secretId, secretKey);
        // 2. 设置 bucket 的区域, COS 地域的简称请参阅 https://cloud.tencent.com/document/product/436/6224
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        // 3. 生成 cos 客户端。
        return new COSClient(cred, clientConfig);
    }
    public String getBucketName(){
        return this.bucketName;
    }

}