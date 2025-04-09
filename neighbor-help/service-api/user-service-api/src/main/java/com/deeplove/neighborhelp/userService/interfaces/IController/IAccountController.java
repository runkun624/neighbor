package com.deeplove.neighborhelp.userService.interfaces.IController;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.deeplove.neighborhelp.userService.interfaces.dto.LoginByWXDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.LoginDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;

import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.ruoyi.common.core.domain.R;
/**
 * 登陆接口
 *
 * @author wenyuhang
 */
@RequestMapping("/user/account")
public interface IAccountController {
    /**
     * 手机号登录注册接口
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
    R<UserSysInfoVo> loginByWx(@RequestBody LoginByWXDto loginByWXDto);

    /**
     * 退出登陆
     *
     * @return message
     */
    @DeleteMapping
    @SaCheckLogin
    R<String> logout();
}
