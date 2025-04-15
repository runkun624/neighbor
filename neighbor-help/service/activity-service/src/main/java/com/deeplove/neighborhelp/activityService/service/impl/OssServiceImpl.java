package com.deeplove.neighborhelp.activityService.service.impl;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.exceptionhandle.ActivityOperateFailException;
//import com.deeplove.neighborhelp.activityService.interfaces.feignClient.FileFeignService;
import com.deeplove.neighborhelp.activityService.service.OssService;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.ruoyi.common.core.domain.R;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author 邹璞
 * @className OssServiceImpl
 * @description
 * @date 2025/3/27 下午1:15
 * @Version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OssServiceImpl implements OssService {
	private final IFileClient fileServiceClient;
	@Override
	public void delete(String fileName, String phone) {
		try {
			// 通过Feign调用文件服务删除接口
			R<Object> response = fileServiceClient.deleteFile(fileName, phone);

			if (!Objects.equals(response.getCode(), "200")) {
				log.error("OSS删除失败 | 路径:{} | 原因:{}", fileName, response.getMsg());
				throw new ActivityOperateFailException(ApiResponse.SYSTEM_ERROR);
			}
		} catch (FeignException e) {
			log.error("Feign调用异常 | URL:{} | 状态:{} | 内容:{}",
					e.request().url(), e.status(), e.contentUTF8());
			throw new ActivityOperateFailException(ApiResponse.SYSTEM_ERROR);
		}

	}
}
