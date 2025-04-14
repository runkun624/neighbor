package com.deeplove.neighborhelp.charityScoreService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.deeplove.neighborhelp.charityScoreService"})
public class CharityScoreServiceApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(CharityScoreServiceApplication.class, args);
    }
}
