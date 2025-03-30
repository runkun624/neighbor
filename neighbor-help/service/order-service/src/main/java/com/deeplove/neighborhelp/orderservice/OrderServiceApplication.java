package com.deeplove.neighborhelp.orderservice;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
 * @Author wangxinran1
 * @Date 2025/3/23 21:31
 **/
@EnableRyFeignClients
@SpringBootApplication
@MapperScan("com.deeplove.neighborhelp.**.mapper") // 指定 Mapper 接口路径
public class OrderServiceApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
