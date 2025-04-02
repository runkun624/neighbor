package com.deeplove.neighborhelp.balanceService;

import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.deeplove.neighborhelp.**.mapper") // 指定 Mapper 接口路径
@EnableRyFeignClients
@SpringBootApplication
public class BalanceServiceApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(BalanceServiceApplication.class, args);
    }
}
