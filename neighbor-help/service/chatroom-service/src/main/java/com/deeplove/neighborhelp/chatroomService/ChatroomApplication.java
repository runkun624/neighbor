package com.deeplove.neighborhelp.chatroomService;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;


@SpringBootApplication
@EnableFeignClients(basePackages = {"com.deeplove.neighborhelp.userService"})
public class ChatroomApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatroomApplication.class, args);
    }
}
