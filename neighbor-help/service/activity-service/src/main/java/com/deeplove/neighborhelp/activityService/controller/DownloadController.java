package com.deeplove.neighborhelp.activityService.controller;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.domain.dto.DownLoadRequestDto;
import com.deeplove.neighborhelp.activityService.domain.dto.RequestDto;
import com.deeplove.neighborhelp.activityService.interfaces.IController.IDownloadController;
import com.deeplove.neighborhelp.activityService.service.IDownloadService;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @author 邹璞
 * @className DownloadController
 * @description
 * @date 2025/3/28 上午12:52
 * @Version 1.0
 */
@Slf4j
@RestController
public class DownloadController implements IDownloadController {
	@Autowired
	private IDownloadService downloadService;
	@Override
	public ResponseEntity<?> downloadFile(DownLoadRequestDto requestDto) {
		Long activityId = requestDto.getActivityId();
		String type = requestDto.getType();
		try {
			byte[] excelBytes = downloadService.generateExcelFile(activityId, type);
			if (excelBytes == null || excelBytes.length == 0) {
				// 返回204 No Content表示无数据
				return ResponseEntity.status(HttpStatus.NO_CONTENT)
						.body(R.fail(ApiResponse.NO_DATA.getCode(), ApiResponse.NO_DATA.getMsg()));
			}
			String fileName = getFileNameByTime();
			// 成功响应：直接返回二进制流
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
			headers.setContentDisposition(ContentDisposition.attachment()
					.filename(URLEncoder.encode(fileName, StandardCharsets.UTF_8))
					.build());
			log.info("文件下载成功");
			return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);

		}catch (Exception e) {
			log.error("文件导出失败, activityId={}, type={}", activityId, type, e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.contentType(MediaType.APPLICATION_JSON)
					.body(R.fail(ApiResponse.FILE_FAILED.getCode(), ApiResponse.FILE_FAILED.getMsg()));
		}
	}

	@Override
	public R<String> downloadQRCode(RequestDto requestDto) {
		Long activityId = requestDto.getActivityId();
		return downloadService.downloadQRCode(activityId);
	}

	private String getFileNameByTime() {
		// 根据时间戳生成文件名逻辑（示例）
		return "activity_" +  System.currentTimeMillis() + ".xlsx";
	}
}
