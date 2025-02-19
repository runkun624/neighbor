package cn.mcug.communityProject.userService.api.feign;

import cn.mcug.communityProject.userService.api.IController.IUserController;
import cn.mcug.communityProject.userService.pojo.Vo.UserVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * UserController的降级响应
 * 使用方法：
 * - 继承IUserController实现feign客户端
 * - 在feign注解中添加@FeignClient(value = "user-service", fallback = IUserControllerFallBack.class)
 */
@Component
public class IUserControllerFallBack implements IUserController {

    @Override
    public ResponseEntity<R<UserVo>> getUserInfoInvisible(Long id) {
        return null;
    }

    @Override
    public ResponseEntity<R<UserVo>> getUserSelfInfo() {
        return null;
    }

    @Override
    public ResponseEntity<R> updateUserInfo(UserVo userVo) {
        return null;
    }

    @Override
    public ResponseEntity<R> getUserRoles(Long id) {
        return null;
    }
}