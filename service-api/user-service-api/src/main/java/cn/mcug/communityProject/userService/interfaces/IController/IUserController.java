package cn.mcug.communityProject.userService.interfaces.IController;

import cn.mcug.communityProject.userService.interfaces.dto.UserProfileEditDto;
import cn.mcug.communityProject.userService.interfaces.vo.UserBasicVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 用户模块接口
 *
 * @author wenyuhang
 */
public interface IUserController {

    String PUBLIC_API_PREFIX = "/user";


    /**
     * 根据id获取用户介绍信息，隐藏敏感资料，用于普通用户查看其它用户时展示其基本资料
     *
     * @param userId Long
     * @return UserBasicVo
     */
    @GetMapping(PUBLIC_API_PREFIX + "/{userId}")
    R<UserBasicVo> getUserInfoPublic(@PathVariable long userId);

    /**
     * 获取用户自己的资料
     *
     * @return UserBasicVo
     */
    @GetMapping(PUBLIC_API_PREFIX)
    R<UserBasicVo> getUserInfoSelf();

    /**
     * 修改用户资料
     *
     * @param userProfileEditDto UserBasicVo
     * @return R
     */
    @PutMapping(PUBLIC_API_PREFIX)
    R<Object> updateUserInfo(@RequestBody UserProfileEditDto userProfileEditDto);

}