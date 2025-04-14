package com.deeplove.neighborhelp.activityService.interfaces.feignClient;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.factory.RemoteUserFallbackFactory;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @author 邹璞
 * @className UserClient
 * @description
 * @date 2025/4/1 下午8:35
 * @Version 1.0
 */
/*@FeignClient(value = "ruoyi-system", fallbackFactory = RemoteUserFallbackFactory.class,path="/user")
public interface UserClient {
	@GetMapping("/info/id/{userId}")
	R<LoginUser> infoByUserId(@PathVariable("userId") Long userId);
}*/
