package com.deeplove.neighborhelp.chatroomService.api.factory;


import com.deeplove.neighborhelp.chatroomService.api.RemoteChatroomService;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class RemoteChatroomFallbackFactory implements FallbackFactory<RemoteChatroomService> {
    @Override
    public RemoteChatroomService create(Throwable cause) {
        return null;
    }
}
