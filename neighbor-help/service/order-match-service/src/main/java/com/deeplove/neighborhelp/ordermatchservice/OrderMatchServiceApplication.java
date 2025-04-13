package com.deeplove.neighborhelp.ordermatchservice;

import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @Author wangxinran1
 * @Date 2025/3/23 21:31
 **/
@SpringBootApplication(scanBasePackages = "com.deeplove")
@EnableRyFeignClients(basePackages = {"com.deeplove.neighborhelp", "com.ruoyi"})
@EnableDiscoveryClient
public class OrderMatchServiceApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(OrderMatchServiceApplication.class, args);
    }
}
