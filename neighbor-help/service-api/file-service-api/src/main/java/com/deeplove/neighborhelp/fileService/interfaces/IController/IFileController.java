package com.deeplove.neighborhelp.fileService.interfaces.IController;

import com.ruoyi.common.core.domain.R;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

public interface IFileController {
    String PUBLIC_API_PREFIX = "/file";
    /**
     * 上传照片到腾讯云,为了满足兼容性请将userId转成String传入函数
     * @param file
     * @param userId
     * @return
     */
    @PostMapping(value=PUBLIC_API_PREFIX+"/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> uploadFile (@RequestPart MultipartFile file,@RequestParam String userId);

    /**
     * 删除腾讯云照片，为了满足兼容性请将userId转成String传入函数
     * @param fileName
     * @param userId
     * @return
     */
    @DeleteMapping(value=PUBLIC_API_PREFIX+"/delete")
    public R<Object> deleteFile (@RequestParam String fileName,@RequestParam String userId);

    /**
     * 从腾讯云获取照片url，为了满足兼容性请将userId转成String传入函数
     * @param fileName
     * @param userId
     * @return
     */
    @GetMapping(PUBLIC_API_PREFIX+"/getUrl")
    public R<String> getPhotoUrl (@RequestParam String fileName,@RequestParam String userId);


    @GetMapping(PUBLIC_API_PREFIX+"/fileAuth")
    public ResponseEntity<Void> fileAuth();
}
