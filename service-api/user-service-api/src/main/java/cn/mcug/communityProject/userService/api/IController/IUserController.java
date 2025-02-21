package cn.mcug.communityProject.userService.api.IController;

import cn.mcug.communityProject.userService.api.feign.IUserControllerFallBack;
import cn.mcug.communityProject.userService.pojo.Vo.UserVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 用户模块接口
 * @author wenyuhang
 */
public interface IUserController {

    String PUBLIC_API_PREFIX = "/user";


    /**
     * 根据id获取用户详情信息，隐藏敏感资料
     *
     * @param id Long
     * @return UserVo
     */
    @GetMapping(PUBLIC_API_PREFIX + "/{id}")
    ResponseEntity<R<UserVo>> getUserInfoInvisible(@PathVariable Long id);

    /**
     * 获取用户自己的资料
     *
     * @return UserVo
     */
    @GetMapping(PUBLIC_API_PREFIX)
    ResponseEntity<R<UserVo>> getUserSelfInfo();

    /**
     * 修改用户资料
     *
     * @param userVo UserVo
     * @return R
     */
    @PutMapping(PUBLIC_API_PREFIX)
    ResponseEntity<R> updateUserInfo(@RequestBody UserVo userVo);

}