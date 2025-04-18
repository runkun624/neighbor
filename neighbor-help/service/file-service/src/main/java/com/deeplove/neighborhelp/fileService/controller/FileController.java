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

    public R<String> uploadFile (MultipartFile file,String userId){
        String fileName=cosService.uploadPhoto(file,userId);
        if(fileName==null||fileName.isEmpty()){
            return R.fail(ApiResponse.FILE_UPLOAD_FAILED.getCode(),ApiResponse.FILE_UPLOAD_FAILED.getMsg());
        }
        return R.ok(fileName);
    }

    public R<Object> deleteFile (String fileName,String userId){
        if(!cosService.deletePhoto(fileName, userId)){
            return R.fail(ApiResponse.FILE_DELETE_FAILED.getCode(),ApiResponse.FILE_DELETE_FAILED.getMsg());
        }
        return R.ok();
    }

    public R<String> getPhotoUrl (String fileName, String userId){
        String url=cosService.getPhotoUrl(fileName,userId);
        if(url==null||url.isEmpty()){
            return R.fail(ApiResponse.FILE_GET_FAILED.getCode(),ApiResponse.FILE_GET_FAILED.getMsg());
        }
        return R.ok(url);
    }
}
