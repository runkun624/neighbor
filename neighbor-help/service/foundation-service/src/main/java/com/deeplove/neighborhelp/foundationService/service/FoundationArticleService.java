package com.deeplove.neighborhelp.foundationService.service;

import com.deeplove.neighborhelp.foundationService.domain.dto.InsertFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.SearchFoundationPageDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.UpdateFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.entity.FoundationArticle;
import com.deeplove.neighborhelp.foundationService.domain.vo.SearchFoundationPageVO;

/**
 * 爱心基金文章表 Service 接口
 */
public interface FoundationArticleService  {
    public boolean insertFoundationArticle(InsertFoundationArticleDTO insertFoundationArticleDTO);

    public boolean updateFoundationArticle(UpdateFoundationArticleDTO updateFoundationArticleDTO);

    public boolean deleteFoundationArticle(Long articleId);

    public FoundationArticle getFoundationArticle(Long articleId);

    public SearchFoundationPageVO searchFoundationByPage(SearchFoundationPageDTO searchFoundationPageDTO);

}
