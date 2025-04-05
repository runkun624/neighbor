package com.deeplove.neighborhelp.foundationService.infrastructure.feighFallback;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.foundationService.domain.dto.InsertFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.SearchFoundationPageDTO;
import com.deeplove.neighborhelp.foundationService.domain.dto.UpdateFoundationArticleDTO;
import com.deeplove.neighborhelp.foundationService.domain.entity.FoundationArticle;
import com.deeplove.neighborhelp.foundationService.domain.vo.SearchFoundationPageVO;
import com.deeplove.neighborhelp.foundationService.interfaces.IController.IFoundationController;
import com.ruoyi.common.core.domain.R;
import org.springframework.stereotype.Component;
/**
 * FoundationController的降级响应
 * 使用方法：
 * - 继承IUserController实现feign客户端
 * - 在feign注解中添加@FeignClient(value = "user-service", fallback = IUserControllerFallBack.class)
 */
@Component
public class IFoundationControllerFallBack implements IFoundationController {


    @Override
    public R<SearchFoundationPageVO> getFoundationArticleListForUser(SearchFoundationPageDTO searchFoundationPageDTO) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<FoundationArticle> getFoundationArticleForUser(Long articleId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<SearchFoundationPageVO> getFoundationArticleList(SearchFoundationPageDTO searchFoundationPageDTO) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<FoundationArticle> getFoundationArticle(Long articleId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> insertFoundationArticle(InsertFoundationArticleDTO insertFoundationArticleDTO) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> updateFoundationArticle(UpdateFoundationArticleDTO updateFoundationArticleDTO) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> deleteFoundationArticle(Long articleId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }
}