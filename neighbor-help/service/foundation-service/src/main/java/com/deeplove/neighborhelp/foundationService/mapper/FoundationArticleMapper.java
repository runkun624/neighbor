package com.deeplove.neighborhelp.foundationService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.foundationService.domain.dto.SearchFoundationPageDTO;
import com.deeplove.neighborhelp.foundationService.domain.entity.FoundationArticle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 爱心基金文章表 Mapper 接口
 */
@Mapper
public interface FoundationArticleMapper extends BaseMapper<FoundationArticle> {

    Page<FoundationArticle> pageQuery(@Param("page") Page<FoundationArticle> page, @Param("source") SearchFoundationPageDTO SearchFoundationPageDTO);

}