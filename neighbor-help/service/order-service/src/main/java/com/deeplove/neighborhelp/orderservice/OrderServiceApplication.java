package com.deeplove.neighborhelp.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @Author wangxinran1
 * @Date 2025/3/23 21:31
 **/
@SpringBootApplication(scanBasePackages = {"com.deeplove"})
@EnableFeignClients(basePackages = {
        "com.deeplove.neighborhelp.userService",
        "com.deeplove.neighborhelp.skillService",
        "com.deeplove.neighborhelp.paymentService",
        "com.deeplove.neighborhelp.comment.service",
        "com.deeplove.neighborhelp.balanceService",
        "com.ruoyi"
})
@EnableDiscoveryClient
public class OrderServiceApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
