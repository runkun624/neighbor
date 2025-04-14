package com.deeplove.neighborhelp.activityService.interfaces.feignClient;

import com.deeplove.neighborhelp.fileService.infrastructure.feignFallback.IFileContollerFallBack;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author 邹璞
 * @className FileFeignService
 * @description
 * @date 2025/4/8 上午11:55
 * @Version 1.0
 */
//@FeignClient(name = "file-service",
//		//url = "${file.service.url}",
//		//configuration = FeignMultipartSupportConfig.class,
//		fallbackFactory = IFileContollerFallBack.class)
//public interface FileFeignService {
//	@PutMapping(value = "/file/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//	R<String> uploadFile(@RequestPart("file") MultipartFile file, @RequestParam("phone") String phone);
//	@DeleteMapping(value="/file/delete")
//	R<Object> deleteFile (@RequestParam String fileName,@RequestParam String phone);
//	@GetMapping("/file/getUrl")
//	R<String> getPhotoUrl (@RequestParam String fileName,@RequestParam String phone);
//}