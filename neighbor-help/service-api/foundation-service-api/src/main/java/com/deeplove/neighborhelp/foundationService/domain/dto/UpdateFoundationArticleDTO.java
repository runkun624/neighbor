package com.deeplove.neighborhelp.foundationService.domain.dto;


import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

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
     * 附件图片1
     */
    private MultipartFile imgUrl1;

    /**
     * 附件图片2
     */
    private MultipartFile imgUrl2;

    /**
     * 附件图片3
     */
    private MultipartFile imgUrl3;

    /**
     * 浏览次数
     */
    private Long viewCount;
}
