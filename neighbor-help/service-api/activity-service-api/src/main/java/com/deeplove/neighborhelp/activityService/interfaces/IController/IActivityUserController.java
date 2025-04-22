package com.deeplove.neighborhelp.activityService.interfaces.IController;

import com.deeplove.neighborhelp.activityService.domain.dto.AuthRequestDto;
import com.deeplove.neighborhelp.activityService.domain.vo.UserActivityVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author 邹璞
 * @className IActivityUserController
 * @description 非社区用户关于活动的操作接口
 * @date 2025/3/26 上午12:25
 * @Version 1.0
 */
@RestController
@RequestMapping("/activity")
public interface IActivityUserController {
	/**
	 * 用户报名活动
	 * 除获取用户id和身份外，接口测试完成
	 * @param activityId 活动ID
	 * @return 报名结果（包含用户参与状态）
	 */
	@PostMapping("/user")
	R<UserActivityVo> signUpActivity(@RequestParam("activityId") Long activityId);

	/**
	 * 用户取消报名活动
	 * 除获取用户id和身份外，接口测试完成
	 * @param activityId
	 * @return
	 */
	@PostMapping("/userCancel")
	R<UserActivityVo> cancelRegistrationForActivity(@RequestParam("activityId") Long activityId);

	/**
	 * 用户扫描二维码签到
	 * @param activityId
	 * @return
	 */
	@PutMapping("/register")
	R<Void> signInByQRCode(@RequestParam("activityId") Long activityId);

	/**
	 * 用户点评活动
	 * @param activityId
	 * @param comment
	 * @return
	 */
	@PutMapping(value = "/comment" )
	R<Void> commentActivity(
			@RequestParam("activityId") Long activityId,
			@RequestParam("comment") String comment
	);
	/**
	 * 用户提交优化建议
	 * @param activityId 活动ID（Query参数）
	 * @param suggestion 建议内容（Form参数）
	 * @return 操作结果
	 */
	@PutMapping(value = "/suggest")
	R<Void> submitSuggestion(
			@RequestParam("activityId") Long activityId,
			@RequestParam("suggestion") String suggestion
	);
	@PostMapping("/auth")
	R<Void> submitAuthentication(@RequestBody AuthRequestDto request);

}
