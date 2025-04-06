package com.deeplove.neighborhelp.charityScoreService;

import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableRyFeignClients
@EnableFeignClients(basePackages = {"com.deeplove.neighborhelp.charityScoreService"})
public class CharityScoreServiceApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(CharityScoreServiceApplication.class, args);
    }
}
