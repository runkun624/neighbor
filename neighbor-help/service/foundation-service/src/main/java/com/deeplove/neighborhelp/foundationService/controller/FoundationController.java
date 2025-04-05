package com.deeplove.neighborhelp.foundationService.controller;

import com.deeplove.neighborhelp.foundationService.domain.dto.InsertFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.SearchFoundationPageDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.UpdateFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.entity.FoundationArticle;
import com.deeplove.neighborhelp.foundationService.domain.vo.SearchFoundationPageVO;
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
     * 用户查询基金会文章列表
     */
    @Override
    public R<SearchFoundationPageVO> getFoundationArticleListForUser(SearchFoundationPageDTO searchFoundationPageDTO) {
        SearchFoundationPageVO searchFoundationPageVO=foundationArticleService.searchFoundationByPage(searchFoundationPageDTO);
        if(searchFoundationPageVO==null){
            R.fail(ApiResponse.FOUNDATION_UPLOAD_FAILED.getCode(), ApiResponse.FOUNDATION_UPLOAD_FAILED.getMsg());
        }
        return R.ok(searchFoundationPageVO);
    }

    /**
     * 用户获取基金会文章详情
     */
    @Override
    public R<FoundationArticle> getFoundationArticleForUser(Long articleId) {
        FoundationArticle foundationArticle=foundationArticleService.getFoundationArticle(articleId);
        if(foundationArticle==null){
            R.fail(ApiResponse.FOUNDATION_NOT_FOUND.getCode(), ApiResponse.FOUNDATION_NOT_FOUND.getMsg());
        }
        return R.ok(foundationArticle);
    }

    /**
     * 管理员查询基金会文章列表
     */
    @Override
    public R<SearchFoundationPageVO> getFoundationArticleList(SearchFoundationPageDTO searchFoundationPageDTO) {
        SearchFoundationPageVO searchFoundationPageVO=foundationArticleService.searchFoundationByPage(searchFoundationPageDTO);
        if(searchFoundationPageVO==null){
            R.fail(ApiResponse.FOUNDATION_UPLOAD_FAILED.getCode(), ApiResponse.FOUNDATION_UPLOAD_FAILED.getMsg());
        }
        return R.ok(searchFoundationPageVO);
    }

    /**
     * 管理员获取基金会文章详情
     */
    @Override
    public R<FoundationArticle> getFoundationArticle(Long articleId) {
        FoundationArticle foundationArticle=foundationArticleService.getFoundationArticle(articleId);
        if(foundationArticle==null){
            R.fail(ApiResponse.FOUNDATION_NOT_FOUND.getCode(), ApiResponse.FOUNDATION_NOT_FOUND.getMsg());
        }
        return R.ok(foundationArticle);
    }

    /**
     * 管理员新增基金会文章
     */
    @Override
    public R<Object> insertFoundationArticle(InsertFoundationArticleDTO insertFoundationArticleDTO) {
        boolean success = foundationArticleService.insertFoundationArticle(insertFoundationArticleDTO);
        return success ? R.ok() : R.fail(ApiResponse.FOUNDATION_UPLOAD_FAILED.getCode(), ApiResponse.FOUNDATION_UPLOAD_FAILED.getMsg());
    }

    /**
     * 管理员更新基金会文章
     */
    @Override
    public R<Object> updateFoundationArticle(UpdateFoundationArticleDTO updateFoundationArticleDTO) {
        boolean success = foundationArticleService.updateFoundationArticle(updateFoundationArticleDTO);
        return success ? R.ok() : R.fail(ApiResponse.FOUNDATION_UPDATE_FAILED.getCode(), ApiResponse.FOUNDATION_UPDATE_FAILED.getMsg());
    }

    /**
     * 管理员删除基金会文章
     */
    @Override
    public R<Object> deleteFoundationArticle(Long articleId) {
        boolean success = foundationArticleService.deleteFoundationArticle(articleId);
        return success ? R.ok() : R.fail(ApiResponse.FOUNDATION_DELETE_FAILED.getCode(), ApiResponse.FOUNDATION_DELETE_FAILED.getMsg());
    }

}
