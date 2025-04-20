package com.deeplove.neighborhelp.activityService.controller;


import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.domain.dto.AuthRequestDto;
import com.deeplove.neighborhelp.activityService.domain.vo.UserActivityVo;
import com.deeplove.neighborhelp.activityService.interfaces.IController.IActivityUserController;
import com.deeplove.neighborhelp.activityService.mapper.ActivityMapper;
import com.deeplove.neighborhelp.activityService.service.IAuthenticationService;
import com.ruoyi.common.core.domain.R;
import com.deeplove.neighborhelp.activityService.service.IActivityUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author 邹璞
 * @className ActivityUserController
 * @description 非社区用户关于活动的操作接口
 * @date 2025/3/26 上午12:27
 * @Version 1.0
 */
@RestController
public class ActivityUserController implements IActivityUserController {
	@Autowired
	private IActivityUserService activityUserService;
	@Autowired
	private ActivityMapper activityMapper;
	@Autowired
	private IAuthenticationService authenticationService;


	@Override
	public R<UserActivityVo> signUpActivity(Long activityId) {

		return activityUserService.signUpActivity(activityId);
	}

	@Override
	public R<UserActivityVo> cancelRegistrationForActivity(Long activityId) {
		//取消报名操作是否成功
		boolean signed = activityUserService.cancelRegistrationForActivity(activityId).getData();
		if (signed) {
			UserActivityVo userActivityVo = new UserActivityVo();
			userActivityVo.setSigned(false);
			userActivityVo.setJoined(false);
			return R.ok(userActivityVo);
		}
		return R.fail(ApiResponse.REGISTER_ACTIVITY_FAILED.getCode(), ApiResponse.REGISTER_ACTIVITY_FAILED.getMsg());
	}

	@Override
	public R<Void> signInByQRCode(Long activityId) {
//接收service返回的是否成功以及错误类型
		return  activityUserService.signInByQRCode(activityId);

	}
	@Override
	public R<Void> commentActivity(Long activityId, String comment) {

		return activityUserService.commentActivity(activityId, comment);
	}
	@Override
	public R<Void> submitSuggestion(Long activityId, String suggestion) {
        //接收service返回的是否成功以及错误类型
		return activityUserService.submitSuggestion(activityId, suggestion);
	}

	@Override
	public R<Void> submitAuthentication(AuthRequestDto request) {
		return activityUserService.submitAuthentication(request);
	}
}
