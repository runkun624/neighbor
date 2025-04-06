package com.deeplove.neighborhelp.chatroomService.controller;

import com.deeplove.neighborhelp.chatroomService.service.IMSigService;
import com.deeplove.neighborhelp.chatroomService.api.vo.IMResponseVo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.ruoyi.common.core.domain.R;

@RestController
@RequestMapping("/imUser")
public class IMUserController {
    @Resource
    private IMSigService imSigService;

    /**
     * 获取用户的签名
     * @param userId 用户id
     */
    @GetMapping("/getUerSig")
    public R<String> getUerSig(String userId) {

        return R.ok(imSigService.generateUserSig(userId));
    }

    /**
     * 上传IM用户信息
     *
     * @param userId 用户id
     * @param nick 昵称
     * @param faceUrl 头像链接
     */
    @GetMapping("/uploadIMUser")
    public R<IMResponseVo> uploadIMUser(String userId, String nick, String faceUrl) {
        return R.ok(imSigService.uploadIMUser(userId,nick,faceUrl));
    }

}
