package com.deeplove.neighborhelp.commentService;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;



@SpringBootApplication
@EnableFeignClients(basePackages = {"com.deeplove.neighborhelp.order.service.api",
        "com.deeplove.neighborhelp.userService","com.deeplove.neighborhelp.skillService"})
public class CommentApplication {
    public static void main(String[] args) {
        SpringApplication.run(CommentApplication.class, args);
    }
}
