package com.deeplove.neighborhelp.userService.interfaces.IController;

import com.deeplove.neighborhelp.userService.interfaces.dto.PhoneVerifyDto;
import com.deeplove.community.common.core.response.R;
import org.springframework.web.bind.annotation.*;

/**
 * 手机验证码相关接口
 *
 * @author wenyuhang
 */
@RequestMapping("/phone")
public interface IPhoneController {

    /**
     * 获取手机验证码码
     *
     * @param phone 手机号
     * @return code
     */
    @GetMapping
    R<String> getPhoneCode(@RequestParam String phone);

    /**
     * 检查手机验证码和手机号
     *
     * @param phoneVerifyDto 手机号和验证码
     * @param apiRequire
     * @return accessToken
     */
    @PostMapping
    R<String> checkPhoneCode(@RequestBody PhoneVerifyDto phoneVerifyDto,
                                             @RequestParam String apiRequire);
}
