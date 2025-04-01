package com.deeplove.neighborhelp.skillservice.factory;

import com.deeplove.neighborhelp.skillservice.RemoteSkillService;
import org.springframework.cloud.openfeign.FallbackFactory;

/**
 * @Author wangxinran1
 * @Date 2025/3/31 20:23
 **/
public class RemoteSkillFallbackFactory implements FallbackFactory<RemoteSkillService> {
    @Override
    public RemoteSkillService create(Throwable cause) {
        return null;
    }
}
