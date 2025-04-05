package com.deeplove.neighborhelp.foundationService.domain.dto;


import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;
import lombok.Data;

/**
 * 爱心基金文章创建/更新DTO
 */
@Data
public class InsertFoundationArticleDTO {

    /**
     * 爱心基金文章标题
     */
    @NotBlank(message = "文章标题不能为空")
    private String title;

    /**
     * 爱心基金文章内容
     */
    @NotBlank(message = "文章内容不能为空")
    private String content;

    /**
     * 缩略图(列表展示)
     */
    private MultipartFile imgUrl1;

    /**
     * 附件图片1
     */
    private MultipartFile imgUrl2;

    /**
     * 附件图片2
     */
    private MultipartFile imgUrl3;
}