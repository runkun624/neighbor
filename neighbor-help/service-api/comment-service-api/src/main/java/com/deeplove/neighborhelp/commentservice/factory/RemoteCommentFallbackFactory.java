package com.deeplove.neighborhelp.commentservice.factory;

import com.deeplove.neighborhelp.commentservice.RemoteCommentService;
import org.springframework.cloud.openfeign.FallbackFactory;

/**
 * @Author wangxinran1
 * @Date 2025/3/31 20:40
 **/
public class RemoteCommentFallbackFactory implements FallbackFactory<RemoteCommentService> {
    @Override
    public RemoteCommentService create(Throwable cause) {
        return null;
    }
}
