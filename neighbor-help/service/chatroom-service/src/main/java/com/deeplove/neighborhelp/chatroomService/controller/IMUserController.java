package com.deeplove.neighborhelp.chatroomService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.chatroomService.api.vo.IMResponseVo;
import com.deeplove.neighborhelp.chatroomService.service.IMSigService;
import com.ruoyi.common.core.domain.R;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chatroom")
public class IMUserController {
    @Resource
    private IMSigService imSigService;

    /**
     * 获取用户的签名
     */
    @GetMapping("/getUerSig")
    public R<String> getUerSig() {
        long userId =  StpUtil.getLoginIdAsLong();
        return R.ok(imSigService.generateUserSig(Long.toString(userId)));
        //TODO 可优化
        // return R.ok(imSigService.generateUserSig((String)StpUtil.getLoginId()));
    }

    /**
     * 上传IM用户信息
     * @param nick 昵称
     * @param faceUrl 头像链接
     */
    @GetMapping("/uploadIMUser")
    public R<IMResponseVo> uploadIMUser(String nick, String faceUrl) {
        long userId =  StpUtil.getLoginIdAsLong();
        return R.ok(imSigService.uploadIMUser(Long.toString(userId),nick,faceUrl));
    }

}
