package cn.mcug.communityProject.userService.api.feign;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "sys-user-service")
public interface ISysUserClient {
    void getUser(long loginId);
}
