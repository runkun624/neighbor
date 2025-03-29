package com.deeplove.neighborhelp.chatroomService;

import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EnableRyFeignClients
public class ChatroomApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(ChatroomApplication.class, args);
    }
}
