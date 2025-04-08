package com.deeplove.neighborhelp.skillService;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@MapperScan("com.deeplove.neighborhelp.skillService.mapper")
@EnableDiscoveryClient // 启用服务注册发现
@EnableFeignClients(basePackages = "com.deeplove.neighborhelp.skillService.interfaces.feignClient") // 启用 Feign 客户端
public class SkillServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SkillServiceApplication.class, args);
	}

}
