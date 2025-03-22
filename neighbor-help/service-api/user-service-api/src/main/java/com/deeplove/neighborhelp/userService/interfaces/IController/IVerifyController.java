package com.deeplove.neighborhelp.userService.interfaces.IController;

import com.deeplove.neighborhelp.userService.interfaces.dto.FacialVerifyDto;
import com.deeplove.community.common.core.response.R;
import org.springframework.web.bind.annotation.*;

/**
 * 实名认证相关接口
 *
 * @author wenyuhang
 */
@RequestMapping("/verify")
public interface IVerifyController {
    /**
     * 人脸识别结果鉴定
     *
     * @param facialVerifyDto 用户实名信息、人脸识别结果
     * @return verifyResult 操作码
     */
    @PostMapping
    R<String> checkVerified(@RequestBody FacialVerifyDto facialVerifyDto);
}
