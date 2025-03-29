package com.deeplove.neighborhelp.activityService.controller;


import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.domain.vo.UserActivityVo;
import com.deeplove.neighborhelp.activityService.enums.SuggestSuccessAndFail;
import com.deeplove.neighborhelp.activityService.enums.UserRegistration;
import com.deeplove.neighborhelp.activityService.interfaces.IController.IActivityUserController;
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

	@Override
	public R<UserActivityVo> signUpActivity(Long activityId) {
		//signed表示报名操作是否成功
		boolean signed = activityUserService.signUpActivity(activityId);
		if (signed) {
			UserActivityVo userActivityVo = new UserActivityVo();
			userActivityVo.setSigned(true);
			return R.ok(userActivityVo);
		}
		return R.fail(ApiResponse.REGISTER_ACTIVITY_FAILED.getCode(), ApiResponse.REGISTER_ACTIVITY_FAILED.getMsg());
	}

	@Override
	public R<UserActivityVo> cancelRegistrationForActivity(Long activityId) {
		//取消报名操作是否成功
		boolean signed = activityUserService.cancelRegistrationForActivity(activityId);
		if (signed) {
			UserActivityVo userActivityVo = new UserActivityVo();
			userActivityVo.setSigned(false);
			userActivityVo.setJoined(false);
			return R.ok(userActivityVo);
		}
		return R.fail(ApiResponse.REGISTER_ACTIVITY_FAILED.getCode(), ApiResponse.REGISTER_ACTIVITY_FAILED.getMsg());
	}

	@Override
	public R<String> signInByQRCode(Long activityId) {
//接收service返回的是否成功以及错误类型
		String result = activityUserService.signInByQRCode(activityId);
		return switch (result) {
			case UserRegistration.NO_REGISTERATION -> R.fail(ApiResponse.NO_REGISTERATION.getCode(), ApiResponse.NO_REGISTERATION.getMsg());
			case UserRegistration.DUPLICATE_CKECK -> R.fail(ApiResponse.DUPLICATE_CKECK.getCode(), ApiResponse.DUPLICATE_CKECK.getMsg());
			case UserRegistration.CKECK_FAILED -> R.fail(ApiResponse.CKECK_FAILED.getCode(), ApiResponse.CKECK_FAILED.getMsg());
			case UserRegistration.CKECK_SUCCESS -> R.ok();
			default -> null;
		};
	}

	@Override
	public R<Void> commentActivity(Long activityId, String comment) {

		boolean success = activityUserService.commentActivity(activityId, comment);
		return success ? R.ok() : R.fail(ApiResponse.COMMENT_FAILED.getCode(), ApiResponse.COMMENT_FAILED.getMsg());

	}

	@Override
	public R<Void> submitSuggestion(Long activityId, String suggestion) {
        //接收service返回的是否成功以及错误类型
		String result = activityUserService.submitSuggestion(activityId, suggestion);
		return switch (result) {
			case SuggestSuccessAndFail.SUGGEST_SUCCESS -> R.ok();
			case SuggestSuccessAndFail.DUPLICATE_SUGGESTION -> R.fail(ApiResponse.DUPLICATE_SUGGESTION.getCode(), ApiResponse.DUPLICATE_SUGGESTION.getMsg());
			case SuggestSuccessAndFail.SUGGEST_FAILED -> R.fail(ApiResponse.SUGGEST_FAILED.getCode(), ApiResponse.SUGGEST_FAILED.getMsg());
			default -> null;
		};
	}
}
