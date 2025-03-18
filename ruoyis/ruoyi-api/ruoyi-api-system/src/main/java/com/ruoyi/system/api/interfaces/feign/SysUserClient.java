package com.ruoyi.system.api.interfaces.feign;

import com.ruoyi.system.api.interfaces.IController.ISysUserController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "ruoyi-system", contextId = "sysUser", path = "/user")
public interface SysUserClient extends ISysUserController {
}
