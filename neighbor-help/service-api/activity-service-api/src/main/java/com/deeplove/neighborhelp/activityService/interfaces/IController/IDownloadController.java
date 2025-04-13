package com.deeplove.neighborhelp.activityService.interfaces.IController;

import com.ruoyi.common.core.domain.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author 邹璞
 * @className IDownloadController
 * @description
 * @date 2025/3/28 上午12:51
 * @Version 1.0
 */
@RestController
@RequestMapping("/activity")
public interface IDownloadController {
	/**
	 * 下载评价信息、报名或签到的不同类型用户的数据
	 * 涉及模块间接口调用
	 * @param activityId
	 * @param type
	 * @return
	 */
	@PostMapping("/download")
	ResponseEntity<?> downloadFile(@RequestParam("activityId") Long activityId,
	                                    @RequestParam("type") String type);

	/**
	 * 下载签到二维码
	 * @param activityId
	 * @return
	 */
	@PostMapping("/downloadQRCode")
	R<String> downloadQRCode(@RequestParam("activityId") Long activityId);

}
