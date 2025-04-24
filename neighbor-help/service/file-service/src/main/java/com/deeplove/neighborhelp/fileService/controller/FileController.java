package com.deeplove.neighborhelp.fileService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.fileService.interfaces.IController.IFileController;
import com.deeplove.neighborhelp.fileService.service.CosService;
import com.github.pagehelper.util.StringUtil;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 照片管理
 */
@RestController
public class FileController implements IFileController {

    @Autowired
    CosService cosService;

    /**
     * 上传照片到腾讯云,为了满足兼容性请将userId转成String传入函数
     * @param file
     * @param userId
     * @return
     */
    public R<String> uploadFile (MultipartFile file,String userId){
        String fileName=cosService.uploadPhoto(file,userId);
        if(StringUtil.isEmpty(fileName)){
            return R.fail(ApiResponse.FILE_UPLOAD_FAILED.getCode(),ApiResponse.FILE_UPLOAD_FAILED.getMsg());
        }
        return R.ok(fileName);
    }

    /**
     * 删除腾讯云照片，为了满足兼容性请将userId转成String传入函数
     * @param fileName
     * @param userId
     * @return
     */
    public R<Object> deleteFile (String fileName,String userId){
        if(!cosService.deletePhoto(fileName, userId)){
            return R.fail(ApiResponse.FILE_DELETE_FAILED.getCode(),ApiResponse.FILE_DELETE_FAILED.getMsg());
        }
        return R.ok();
    }

    /**
     * 从腾讯云获取照片url，为了满足兼容性请将userId转成String传入函数
     * @param fileName
     * @param userId
     * @return
     */
    public R<String> getPhotoUrl (String fileName, String userId){
        String url=cosService.getPhotoUrl(fileName,userId);
        if(StringUtil.isEmpty(url)){
            return R.fail(ApiResponse.FILE_GET_FAILED.getCode(),ApiResponse.FILE_GET_FAILED.getMsg());
        }
        return R.ok(url);
    }

    @Override
    public ResponseEntity<Void> fileAuth() {
        if(StpUtil.isLogin()){
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }


}
