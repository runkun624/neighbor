package com.deeplove.neighborhelp.fileService.interfaces.IController;

import com.ruoyi.common.core.domain.R;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

public interface IFileController {
    String PUBLIC_API_PREFIX = "/file";
    /**
     * 上传照片到腾讯云
     * @param file
     * @param phone
     * @return
     */
    @PutMapping(value=PUBLIC_API_PREFIX+"/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> uploadFile (@RequestPart MultipartFile file,@RequestParam String phone);
    /**
     * 删除腾讯云照片
     * @param fileDto
     * @return
     */
    @DeleteMapping(value=PUBLIC_API_PREFIX+"/delete")
    public R<Object> deleteFile (@RequestParam String fileName,@RequestParam String phone);

    /**
     * 从腾讯云获取照片url
     * @param fileName
     * @param phone
     * @return
     */
    @GetMapping(PUBLIC_API_PREFIX+"getUrl")
    public R<String> getPhotoUrl (@RequestParam String fileName,@RequestParam String phone);
}
