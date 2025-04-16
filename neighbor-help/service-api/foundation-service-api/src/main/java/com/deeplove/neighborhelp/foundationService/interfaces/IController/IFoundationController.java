package com.deeplove.neighborhelp.foundationService.interfaces.IController;

import com.deeplove.neighborhelp.foundationService.domain.dto.InsertFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.SearchFoundationPageDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.UpdateFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.entity.FoundationArticle;
import com.deeplove.neighborhelp.foundationService.domain.vo.SearchFoundationPageVO;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;

public interface IFoundationController {
    String PUBLIC_API_PREFIX = "/foundation";

    /**
     * 用户获取基金会文章列表
     */
    @PostMapping(PUBLIC_API_PREFIX+"/getArticleList")
    public R<SearchFoundationPageVO> getFoundationArticleListForUser(@RequestBody SearchFoundationPageDTO searchFoundationPageDTO);

    /**
     * 用户获取基金会文章详情
     */
    @GetMapping(PUBLIC_API_PREFIX+"/getArticle/{articleId}")
    public R<FoundationArticle> getFoundationArticleForUser(@PathVariable("articleId") Long articleId);

    /**
     * 管理员获取基金会文章列表
     */
    @PostMapping(PUBLIC_API_PREFIX+"/admin/getArticleList")
    public R<SearchFoundationPageVO> getFoundationArticleList(@RequestBody SearchFoundationPageDTO searchFoundationPageDTO);


    /**
     * 管理员获取基金会文章详情
     */
    @GetMapping(PUBLIC_API_PREFIX+"/admin/getArticle/{articleId}")
    public R<FoundationArticle> getFoundationArticle(@PathVariable("articleId") Long articleId);

    /**
     * 管理员新增基金会文章
     */
    @PostMapping(PUBLIC_API_PREFIX+"/addArticle")
    public R<Object> insertFoundationArticle(@ModelAttribute InsertFoundationArticleDTO insertFoundationArticleDTO);

    /**
     * 管理员更新基金会文章
     */
    @PutMapping(PUBLIC_API_PREFIX+"/updateArticle")
    public R<Object> updateFoundationArticle(@ModelAttribute UpdateFoundationArticleDTO updateFoundationArticleDTO);

    /**
     * 管理员删除基金会文章
     */
    @DeleteMapping(PUBLIC_API_PREFIX+"/deleteArticle/{articleId}")
    public R<Object> deleteFoundationArticle(@PathVariable Long articleId);

}
