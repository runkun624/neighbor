package com.deeplove.neighborhelp.userService.interfaces.IController;

import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserPhoneEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserRealProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.VerifyVolunteerDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.VerifyVolunteerVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户模块接口
 *
 * @author wenyuhang
 */

public interface IUserController {

    String PUBLIC_API_PREFIX = "/user";

    /**
     * 普通用户查看其它用户的基本资料
     *
     * @param userId Long
     * @return UserBasicVo
     */
    @GetMapping(PUBLIC_API_PREFIX + "/profile/{userId}")
    R<UserProfileVo> getUserPublicProfile(@PathVariable long userId);

    /**
     * 获取用户自己的资料
     *
     * @return UserBasicVo
     */
    @GetMapping(PUBLIC_API_PREFIX + "/profile")
    R<User> getUserSelfProfile();

    /**
     * 修改用户资料
     *
     * @param userProfileEditDto UserBasicVo
     * @return R
     */
    @PutMapping(value=PUBLIC_API_PREFIX + "/profile",consumes = "application/json")
    R<Object> updateUserInfo(@RequestBody UserProfileEditDto userProfileEditDto);

    /**
     * 修改用户手机号
     *
     * @param userPhoneEditDto 用户新手机号
     * @return R
     */
    @PutMapping(PUBLIC_API_PREFIX + "/phone")
    R<Object> updatePhone(@RequestBody UserPhoneEditDto userPhoneEditDto);

    /**
     * 删除用户
     *
     * @return R
     */
    @DeleteMapping(PUBLIC_API_PREFIX+"/{verifyResult}")
    R<Object> deleteUser(@PathVariable String verifyResult);

    @GetMapping(PUBLIC_API_PREFIX + "/sysinfo/{userId}")
    R<UserSysInfoVo> getSysInfo(@PathVariable Long userId);

    /**
     * 查询用户是否实名
     * @return
     */
    @GetMapping(PUBLIC_API_PREFIX+"verify")
    R<String> checkVerified();

    /**
     * 修改用户实名信息
     *
     * @param userRealProfileEditDto 用户实名信息
     * @return R
     */
    @PutMapping(PUBLIC_API_PREFIX + "/verify")
    R<Object> updateVerify(@RequestBody UserRealProfileEditDto userRealProfileEditDto);

    /**
     * 社工认证
     * @return
     */
    @PutMapping("verify/volunteer")
    R<VerifyVolunteerVo> verifyVolunteer(@RequestPart List<MultipartFile> pictures);

    /**
     * 更新头像
     * @return
     */
    @PutMapping(value = PUBLIC_API_PREFIX+"/avatar")
    R<Object> updateAvatar(@RequestPart MultipartFile file);


    /**
     * 内部调用接口
     * @param UserIds
     * @return
     */
    List<UserSysInfoVo> getUserListByIds(List<Long> UserIds);
}