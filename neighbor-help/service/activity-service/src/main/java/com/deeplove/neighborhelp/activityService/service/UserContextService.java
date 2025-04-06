package com.deeplove.neighborhelp.activityService.service;

/**
 * @author 邹璞
 * @className UserContextService
 * @description
 * @date 2025/4/1 下午9:13
 * @Version 1.0
 */
public interface UserContextService {
	Long getCurrentUserId();
	String getCurrentUserRole(Long userId);
}
