package cn.mcug.communityProject.userService.interfaces.IController;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.mcug.communityProject.userService.interfaces.dto.LoginDto;
import cn.mcug.communityProject.userService.interfaces.vo.UserSysInfoVo;
import cn.mcug.communityProject.common.core.response.R;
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
public interface IAccountController {
    /**
     * 通用登陆接口
     *
     * @param loginDto phone, verifyResult
     * @return accessToken
     **/
    @PostMapping
    R<UserSysInfoVo> login(@RequestBody LoginDto loginDto);

    /**
     * 微信登陆
     *
     * @return verifyResult
     */
    @PostMapping("/wx")
    R<String> loginByWx(@RequestBody String code);

    /**
     * 退出登陆
     *
     * @return message
     */
    @DeleteMapping
    @SaCheckLogin
    R<String> logout();
}
