/*
package com.deeplove.neighborhelp.activityService.interfaces.feignClient;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.feignFallback.IUserControllerFallBack;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

*/
/**
 * @author 邹璞
 * @className UserFeignService
 * @description
 * @date 2025/4/8 上午11:54
 * @Version 1.0
 *//*

@FeignClient(name = "user-service",fallbackFactory = IUserControllerFallBack.class)
public interface UserFeignService {
	@GetMapping("/user/profile")
	R<User> getUserSelfProfile();

	@PostMapping("/user/list")
	R<List<UserInfoByIdVo>> getUserListByIds(@RequestBody List<Long> userIds);
}
// 降级实现类
@Component
class UserServiceFallback implements UserFeignService {

	@Override
	public R<User> getUserSelfProfile() {
		return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
	}

	@Override
	public R<List<UserInfoByIdVo>> getUserListByIds(List<Long> userIds) {
		return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
	}
}
*/
