package cn.mcug.communityProject.userService.infrastructure.feignClient;

import cn.mcug.communityProject.userService.domain.entity.SysUser;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "sys-user-service")
public interface ISysUserClient {
    SysUser getUser(long userId);
}
