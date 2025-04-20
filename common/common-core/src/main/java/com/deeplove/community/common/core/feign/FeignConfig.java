package com.deeplove.community.common.core.feign;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {
    @Bean
    public RequestInterceptor feignTokenInterceptor() {
        return new FeignTokenInterceptor();
    }
}
