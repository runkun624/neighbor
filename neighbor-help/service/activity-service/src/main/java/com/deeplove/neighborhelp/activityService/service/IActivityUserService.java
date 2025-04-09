package com.deeplove.neighborhelp.activityService.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.enums.SuggestionResultEnum;
import com.deeplove.neighborhelp.activityService.enums.UserRegistration;
import com.ruoyi.common.core.domain.R;

/**
 * @author 邹璞
 * @className IActivityUserService
 * @description 用户活动接口  服务类
 * @date 2025/3/26 上午12:43
 * @Version 1.0
 */
public interface IActivityUserService extends IService<ActivityUser> {
	/**
	 * 用户报名活动
	 * @param activityId
	 * @return
	 */
	R<Boolean> signUpActivity(Long activityId);

	/**
	 * 用户取消报名活动
	 * @param activityId
	 * @return
	 */
	R<Boolean> cancelRegistrationForActivity(Long activityId);

	/**
	 * 用户扫描二维码签到
	 *
	 * @param activityId
	 * @return
	 */
	R<UserRegistration> signInByQRCode(Long activityId);

	/**
	 * 用户评论活动
	 * @param activityId
	 * @param comment
	 * @return
	 */
	boolean commentActivity(Long activityId, String comment);


	/**
	 * 用户提交建议
	 *
	 * @param activityId
	 * @param suggestion
	 * @return
	 */
	SuggestionResultEnum submitSuggestion(Long activityId, String suggestion);
}
