package com.deeplove.neighborhelp;

import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
@EnableRyFeignClients
public class CreditScoreApplication {
    public static void main(String[] args) {
        System.out.println("Hello world!");
    }
}