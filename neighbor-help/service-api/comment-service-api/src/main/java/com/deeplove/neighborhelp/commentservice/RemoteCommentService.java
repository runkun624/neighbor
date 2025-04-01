package com.deeplove.neighborhelp.commentservice;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.commentservice.domain.Comment;
import com.deeplove.neighborhelp.commentservice.factory.RemoteCommentFallbackFactory;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * TODO 实现该模块式需要增加mapping地址， 与controller层一致
 **/
@FeignClient(contextId = "remoteCommentService", value = ServiceNameConstants.COMMENT_SERVICE, fallbackFactory = RemoteCommentFallbackFactory.class)
public interface RemoteCommentService {
    R<Comment> getCommentByUserId(@PathVariable long userId);
}
