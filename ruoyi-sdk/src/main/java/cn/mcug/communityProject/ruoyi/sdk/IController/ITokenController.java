package cn.mcug.communityProject.ruoyi.sdk.IController;

import cn.mcug.communityProject.ruoyi.sdk.pojo.RuoYiLoginBody;
import cn.mcug.communityProject.ruoyi.sdk.pojo.RuoYiR;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "token-service")
public interface ITokenController {
    @PostMapping("login")
    RuoYiR<?> login(@RequestBody RuoYiLoginBody form);

    @DeleteMapping("logout")
    RuoYiR<?> logout(HttpServletRequest request);

    @PostMapping("refresh")
    RuoYiR<?> refresh(HttpServletRequest request);

    @PostMapping("register")
    RuoYiR<?> register(@RequestBody RuoYiLoginBody registerBody);
}
