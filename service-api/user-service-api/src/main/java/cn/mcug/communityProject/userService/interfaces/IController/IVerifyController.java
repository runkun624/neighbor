package cn.mcug.communityProject.userService.interfaces.IController;

import cn.mcug.communityProject.userService.interfaces.dto.FacialVerifyDto;
import cn.mcug.communityProject.userService.interfaces.vo.VerifyVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 实名认证相关接口
 *
 * @author wenyuhang
 */
@RequestMapping("/verify")
public interface IVerifyController {
    @GetMapping
    ResponseEntity<R<VerifyVo>> getVerify();

    /**
     * 人脸识别结果鉴定
     *
     * @param facialVerifyDto 用户实名信息、人脸识别结果
     * @return verifyResult 操作码
     */
    @PostMapping
    ResponseEntity<R<String>> checkVerified(@RequestBody FacialVerifyDto facialVerifyDto);

    /**
     * 初次实名认证使用该接口（更新用户实名信息）
     *
     * @param facialVerifyDto 用户实名信息、人脸识别结果
     * @return R
     */
    @PutMapping
    ResponseEntity<R> updateVerify(@RequestBody FacialVerifyDto facialVerifyDto);
}
