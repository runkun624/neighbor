package com.deeplove.neighborhelp.fileService;

import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableRyFeignClients
@EnableFeignClients(basePackages = {"com.deeplove.neighborhelp.fileService"})
public class FileServiceApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(FileServiceApplication.class, args);
    }
}
