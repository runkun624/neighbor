package cn.mcug.communityProject.userService.interfaces.IController;

import cn.mcug.communityProject.userService.interfaces.dto.FacialVerifyDto;
import cn.mcug.communityProject.userService.interfaces.vo.VerifyVo;
import cn.mcug.communityProject.utils.R;
import org.springframework.web.bind.annotation.*;

/**
 * 实名认证相关接口
 *
 * @author wenyuhang
 */
@RequestMapping("/verify")
public interface IVerifyController {
    /**
     * 人脸识别结果鉴定
     *
     * @param facialVerifyDto 用户实名信息、人脸识别结果
     * @return verifyResult 操作码
     */
    @PostMapping
    R<String> checkVerified(@RequestBody FacialVerifyDto facialVerifyDto);
}
