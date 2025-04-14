package com.deeplove.neighborhelp.foundationService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.deeplove.neighborhelp.foundationService",
                                    "com.deeplove.neighborhelp.fileService"})
public class FoundationServiceApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(FoundationServiceApplication.class, args);
    }
}
