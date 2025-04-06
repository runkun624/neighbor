package com.deeplove.neighborhelp.activityService.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.activityService.interfaces.feignClient.UserClient;
import com.deeplove.neighborhelp.activityService.service.UserContextService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.model.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * @author 邹璞
 * @className UserContextServiceImpl
 * @description
 * @date 2025/4/1 下午9:14
 * @Version 1.0
 */
@Service
@RequiredArgsConstructor
public class UserContextServiceImpl implements UserContextService {
	private final UserClient sysUserClient;
	@Override
	public Long getCurrentUserId() {
		//TODO 测试时按情况可固定userid
		return (long) StpUtil.getLoginId();
	}

	@Override
	public String getCurrentUserRole(Long userId) {
		R<LoginUser> response = sysUserClient.infoByUserId(userId);
		List<String> roles = response.getData().getRoles().stream().toList();
		//返回用户权限最高的身份，village>organization>worker>user
		if (roles.contains(UserRoleEnum.VILLAGE.getValue())) {
			return UserRoleEnum.VILLAGE.getValue();
		} else if (roles.contains(UserRoleEnum.ORGANIZATION.getValue())) {
			return UserRoleEnum.ORGANIZATION.getValue();
		} else if (roles.contains(UserRoleEnum.WORKER.getValue())) {
			return UserRoleEnum.WORKER.getValue();
		} else if (roles.contains(UserRoleEnum.USER.getValue())) {
			return UserRoleEnum.USER.getValue();
		}
		return "";
	}
}
