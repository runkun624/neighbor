package com.ruoyi.gateway.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 业务接口配置
 *
 * @author ruoyi
 */
@Setter
@Getter
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "security.client")
public class ClientApiProperties {
    private String clientApiPerFix = "client-api";
    /**
     * 无需auth的接口
     */
    private List<String> authWhite = new ArrayList<>();

    /**
     * 需要auth的接口
     */
    private List<String> auth = new ArrayList<>();

    /**
     * 需要admin权限的接口
     */
    private List<String> adminApi = new ArrayList<>();
}
