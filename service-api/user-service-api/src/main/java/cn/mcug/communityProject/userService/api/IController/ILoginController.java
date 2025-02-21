package cn.mcug.communityProject.userService.api.IController;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.mcug.communityProject.userService.pojo.Dto.LoginDto;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 登陆接口
 *
 * @author wenyuhang
 */
@RequestMapping("/account")
public interface ILoginController {
    /**
     * 通用登陆接口
     *
     * @param loginDto phone, verifyResult
     * @return accessToken
     **/
    @PostMapping
    ResponseEntity<R<String>> login(@RequestBody LoginDto loginDto);

    /**
     * 微信登陆
     *
     * @return verifyResult
     */
    @PostMapping("/wx")
    ResponseEntity<R<String>> loginByWx(@RequestBody String code);

    /**
     * 注销账户
     *
     * @param accessToken 通过手机号或人脸识别获取操作token
     * @return message
     */
    @DeleteMapping
    @SaCheckLogin
    ResponseEntity<R<String>> logout(@RequestBody String accessToken);
}
