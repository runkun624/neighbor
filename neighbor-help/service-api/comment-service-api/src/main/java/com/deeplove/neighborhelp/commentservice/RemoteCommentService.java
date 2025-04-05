package com.deeplove.neighborhelp.commentservice;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.commentservice.domain.Comment;
import com.deeplove.neighborhelp.commentservice.factory.RemoteCommentFallbackFactory;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;

/**
 * TODO 实现该模块式需要增加mapping地址， 与controller层一致
 **/
@FeignClient(contextId = "remoteCommentService", value = ServiceNameConstants.COMMENT_SERVICE, fallbackFactory = RemoteCommentFallbackFactory.class)
public interface RemoteCommentService {
    R<Comment> getCommentByUserId(@PathVariable long userId);

    /**
     * 根据用户id获取最终评分
     *
     * @param userId 邻工id
     * @return 最终评分
     */
    R<BigDecimal> getFinalScoreByUserId(@PathVariable long userId);
}
