package cn.mcug.communityProject.userService.interfaces.IController;

import cn.mcug.communityProject.userService.interfaces.dto.PhoneVerifyDto;
import cn.mcug.communityProject.common.core.response.R;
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
