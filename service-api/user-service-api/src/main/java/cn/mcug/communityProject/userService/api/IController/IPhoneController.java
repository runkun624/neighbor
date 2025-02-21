package cn.mcug.communityProject.userService.api.IController;

import cn.mcug.communityProject.userService.pojo.Dto.PhoneVerifyDto;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 手机验证码相关接口
 *
 * @author wenyuhang
 */
@RequestMapping("/phone")
public interface IPhoneController {

    /**
     * 获取手机验证码
     *
     * @param phone 手机号
     * @return code
     */
    @GetMapping
    ResponseEntity<R<String>> getPhoneCode(@RequestParam String phone);

    /**
     * 检查手机验证码和手机号
     *
     * @param phoneVerifyDto 手机号和验证码
     * @param apiRequire
     * @return accessToken
     */
    @PostMapping
    ResponseEntity<R<String>> checkPhoneCode(@RequestBody PhoneVerifyDto phoneVerifyDto,
                                             @RequestParam String apiRequire);

    /**
     * 更新手机号
     *
     * @param phoneVerifyDto 新手机号和token许可
     * @return R
     */
    @PutMapping
    ResponseEntity<R> updatePhone(@RequestBody PhoneVerifyDto phoneVerifyDto);
}
