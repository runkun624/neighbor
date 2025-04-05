package com.deeplove.neighborhelp.skillService.util;

import cn.dev33.satoken.stp.StpUtil;
import com.ruoyi.system.api.interfaces.feign.SysUserClient;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author 邹璞
 * @className UserContextUtils
 * @description
 * @date 2025/4/2 下午9:26
 * @Version 1.0
 */
public class UserContextUtils {

	public static Long getCurrentUserId() {
		//TODO 测试时按情况可固定userid
		//return (long) StpUtil.getLoginId();
		return 4L;
	}
}
