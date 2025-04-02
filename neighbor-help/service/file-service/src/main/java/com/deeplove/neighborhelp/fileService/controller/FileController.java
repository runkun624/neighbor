package com.deeplove.neighborhelp.fileService.controller;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.fileService.interfaces.IController.IFileController;
import com.deeplove.neighborhelp.fileService.service.CosService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 照片管理
 */
@RestController
public class FileController implements IFileController {

    @Autowired
    CosService cosService;

    public R<String> uploadFile (MultipartFile file,String phone){
        String fileName=cosService.uploadPhoto(file,phone);
        return R.ok(fileName);
    }

    public R<Object> deleteFile (String fileName,String phone){
        if(!cosService.deletePhoto(fileName, phone)){
            return R.fail(ApiResponse.FILE_DELETE_FAILED.getCode(),ApiResponse.FILE_DELETE_FAILED.getMsg());
        }
        return R.ok();
    }

    public R<String> getPhotoUrl (String fileName, String phone){
        String url=cosService.getPhotoUrl(fileName,phone);
        return R.ok(url);
    }
}
