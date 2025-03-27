package com.deeplove.neighborhelp.activityService.interfaces.IController;

import org.springframework.http.ResponseEntity;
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
	@RequestMapping("/download")
	ResponseEntity<?> downloadFile(@RequestParam("activityId") Long activityId,
	                                    @RequestParam("type") String type);

}
