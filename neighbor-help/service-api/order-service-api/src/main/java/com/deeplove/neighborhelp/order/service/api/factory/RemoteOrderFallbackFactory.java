package com.deeplove.neighborhelp.order.service.api.factory;

import com.deeplove.neighborhelp.order.service.api.RemoteOrderService;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Author wangxinran1
 * @Date 2025/3/22 20:35
 **/
@Component
public class RemoteOrderFallbackFactory implements FallbackFactory<RemoteOrderService> {
    @Override
    public RemoteOrderService create(Throwable cause) {
        return null;
    }
}
