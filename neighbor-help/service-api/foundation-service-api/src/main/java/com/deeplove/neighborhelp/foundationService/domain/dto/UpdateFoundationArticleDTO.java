package com.deeplove.neighborhelp.foundationService.domain.dto;


import lombok.Data;

@Data
public class UpdateFoundationArticleDTO {
    private Long id;

    /**
     * 文章标题
     */
    private String title;

    /**
     * 文章内容(HTML格式)
     */
    private String content;

    /**
     * 浏览次数
     */
    private Long viewCount;
}
