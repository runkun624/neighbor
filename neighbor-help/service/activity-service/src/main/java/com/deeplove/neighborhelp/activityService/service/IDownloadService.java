package com.deeplove.neighborhelp.activityService.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.ruoyi.common.core.domain.R;

import java.io.IOException;

/**
 * @author 邹璞
 * @className IDownloadService
 * @description
 * @date 2025/3/28 上午1:16
 * @Version 1.0
 */
public interface IDownloadService extends IService<ActivityUser> {
	/**
	 * 生成Excel文件
	 * @param activityId
	 * @param type
	 * @return
	 */
	byte[] generateExcelFile(Long activityId, String type) throws IOException;

	R<String> downloadQRCode(Long activityId);
}
