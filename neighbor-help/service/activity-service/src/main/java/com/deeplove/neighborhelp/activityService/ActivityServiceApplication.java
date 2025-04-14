package com.deeplove.neighborhelp.activityService;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

//@SpringBootApplication(exclude = {
//        cn.dev33.satoken.dao.alone.SaAloneRedisInject.class // 明确排除独立 Redis 模块
//})
@SpringBootApplication
@EnableDiscoveryClient // 启用服务注册发现
@MapperScan("com.deeplove.neighborhelp.activityService.mapper") // 指定Mapper接口路径
@EnableFeignClients(basePackages = {"com.deeplove.neighborhelp.activityService.interfaces.feignClient",
		                            "com.deeplove.neighborhelp.fileService",
				                    "com.deeplove.neighborhelp.userService",
		"com.ruoyi.system.api"
}) // 启用 Feign 客户端
@EnableAsync // 启用异步支持
public class ActivityServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(ActivityServiceApplication.class, args);
	}

}
