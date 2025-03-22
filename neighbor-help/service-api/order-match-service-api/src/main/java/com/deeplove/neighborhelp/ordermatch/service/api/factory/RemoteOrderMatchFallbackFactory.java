package com.deeplove.neighborhelp.ordermatch.service.api.factory;

import com.deeplove.neighborhelp.ordermatch.service.api.RemoteOrderMatchService;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Author wangxinran1
 * @Date 2025/3/22 20:43
 **/
@Component
public class RemoteOrderMatchFallbackFactory  implements FallbackFactory<RemoteOrderMatchService> {
    @Override
    public RemoteOrderMatchService create(Throwable cause) {
        return null;
    }
}
