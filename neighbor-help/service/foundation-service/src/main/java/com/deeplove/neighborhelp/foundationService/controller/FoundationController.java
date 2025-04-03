package com.deeplove.neighborhelp.foundationService.controller;

import com.deeplove.neighborhelp.foundationService.domain.dto.InsertFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.UpdateFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.interfaces.IController.IFoundationController;
import com.deeplove.neighborhelp.foundationService.service.FoundationArticleService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import com.deeplove.community.common.core.response.ApiResponse;

/**
 * 基金会模块管理
 */
@RestController
public class FoundationController implements IFoundationController {

    @Autowired
    FoundationArticleService foundationArticleService;

    /**
     * 新增基金会文章
     */
    @Override
    public R<Object> insertFoundationArticle(InsertFoundationArticleDTO insertFoundationArticleDTO) {
        boolean success = foundationArticleService.insertFoundationArticle(insertFoundationArticleDTO);
        return success ? R.ok() : R.fail(ApiResponse.FOUNDATION_UPLOAD_FAILED.getCode(), ApiResponse.FOUNDATION_UPLOAD_FAILED.getMsg());
    }

    /**
     * 更新基金会文章
     */
    @Override
    public R<Object> updateFoundationArticle(UpdateFoundationArticleDTO updateFoundationArticleDTO) {
        boolean success = foundationArticleService.updateFoundationArticle(updateFoundationArticleDTO);
        return success ? R.ok() : R.fail(ApiResponse.FOUNDATION_UPDATE_FAILED.getCode(), ApiResponse.FOUNDATION_UPDATE_FAILED.getMsg());
    }

    /**
     * 删除基金会文章
     */
    @Override
    public R<Object> deleteFoundationArticle(Long articleId) {
        boolean success = foundationArticleService.deleteFoundationArticle(articleId);
        return success ? R.ok() : R.fail(ApiResponse.FOUNDATION_DELETE_FAILED.getCode(), ApiResponse.FOUNDATION_DELETE_FAILED.getMsg());
    }

}
