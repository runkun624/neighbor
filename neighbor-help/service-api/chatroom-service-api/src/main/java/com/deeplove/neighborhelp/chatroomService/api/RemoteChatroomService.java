package com.deeplove.neighborhelp.chatroomService.api;


import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.chatroomService.api.factory.RemoteChatroomFallbackFactory;
import com.deeplove.neighborhelp.chatroomService.api.vo.IMResponseVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(contextId = "remoteChatroomService", value = ServiceNameConstants.CHATROOM_SERVICE,fallbackFactory = RemoteChatroomFallbackFactory.class)
@RequestMapping("/chatroom")
public interface RemoteChatroomService {




    /**
     * 获取用户的签名
     * @param userId 用户id
     */
    @GetMapping("/getUerSig")
    R getUerSig(String userId);

    /**
     * 上传IM用户信息
     *
     * @param userId 用户id
     * @param nick 昵称
     * @param faceUrl 头像链接
     */
    @GetMapping("/uploadIMUser")
    R<IMResponseVo> UploadIMUser(String userId, String nick, String faceUrl);

}
