package cn.mcug.communityProject.userService.api.feign;

import cn.mcug.communityProject.userService.pojo.Dto.FacialVerifyDto;
import cn.mcug.communityProject.userService.pojo.Dto.LoginDto;
import cn.mcug.communityProject.userService.pojo.Dto.PhoneVerifyDto;
import cn.mcug.communityProject.userService.pojo.Vo.UserVo;
import cn.mcug.communityProject.userService.pojo.Vo.VerifyVo;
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
public class IUserControllerFallBack implements IUserClient {
    @Override
    public ResponseEntity<R<String>> login(LoginDto loginDto) {
        return null;
    }

    @Override
    public ResponseEntity<R<String>> loginByWx(String code) {
        return null;
    }

    @Override
    public ResponseEntity<R<String>> logout(String token) {
        return null;
    }

    @Override
    public ResponseEntity<R<String>> getPhoneCode(String phone) {
        return null;
    }

    @Override
    public ResponseEntity<R<String>> checkPhoneCode(PhoneVerifyDto phoneVerifyDto, String apiRequire) {
        return null;
    }

    @Override
    public ResponseEntity<R> updatePhone(PhoneVerifyDto phoneVerifyDto) {
        return null;
    }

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
    public ResponseEntity<R<VerifyVo>> getVerify() {
        return null;
    }

    @Override
    public ResponseEntity<R<String>> checkVerified(FacialVerifyDto facialVerifyDto) {
        return null;
    }

    @Override
    public ResponseEntity<R> updateVerify(FacialVerifyDto facialVerifyDto) {
        return null;
    }
}