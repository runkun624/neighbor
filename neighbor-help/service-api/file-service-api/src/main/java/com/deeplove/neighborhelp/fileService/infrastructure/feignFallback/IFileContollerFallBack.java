package com.deeplove.neighborhelp.fileService.infrastructure.feignFallback;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.domain.R;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * FileController的降级响应
 * 使用方法：
 * - 继承IFileController实现feign客户端
 * - 在feign注解中添加@FeignClient(value = "file-service", fallback = IFileControllerFallBack.class)
 */
@Component
public class IFileContollerFallBack implements IFileClient {
    @Override
    public R<String> uploadFile(MultipartFile file, String userId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> deleteFile(@RequestParam String fileName,@RequestParam String userId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<String> getPhotoUrl(@RequestParam String fileName, @RequestParam String userId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public ResponseEntity<Void> fileAuth() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
