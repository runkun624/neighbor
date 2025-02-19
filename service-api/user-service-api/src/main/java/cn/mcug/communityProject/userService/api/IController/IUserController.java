package cn.mcug.communityProject.userService.api.IController;

import cn.mcug.communityProject.userService.pojo.Vo.UserVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public interface IUserController {

    String PUBLIC_API_PREFIX = "/user";
    String INNER_API_PREFIX = "/inner-api";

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

    /**
     * 根据id获取该用户角色
     *
     * @param id
     * @return
     */
    @GetMapping(INNER_API_PREFIX + "/{id}")
    ResponseEntity<R> getUserRoles(@PathVariable Long id);
}