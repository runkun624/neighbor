package com.deeplove.neighborhelp.activityService.util;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.ruoyi.common.core.domain.R;

import java.util.List;

/**
 * @author 邹璞
 * @className ConvertUtils
 * @description
 * @date 2025/3/27 上午12:16
 * @Version 1.0
 */
public class ConvertUtils {
	public static String safeToString(Object obj) {
		return obj != null ? obj.toString() : "";
	}
//	public static Long getCurrentUserId() {
//		return StpUtil.getLoginIdAsLong();
//	}
public static String getCurrentUserRole(List<String> roles) {
//	R<User> response = sysUserClient.getUserSelfProfile();
//	List<String> roles = response.getData().getRoleKeys();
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
