package com.deeplove.neighborhelp.foundationService.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 爱心基金文章表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("foundation_article")
public class FoundationArticle implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 文章ID(雪花ID)
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 文章标题
     */
    @TableField("title")
    private String title;

    /**
     * 文章内容(HTML格式)
     */
    @TableField("content")
    private String content;

    /**
     * 缩略图URL(列表展示)
     */
    @TableField("img_url1")
    private String imgUrl1;

    /**
     * 附件图片1
     */
    @TableField("img_url2")
    private String imgUrl2;

    /**
     * 附件图片2
     */
    @TableField("img_url3")
    private String imgUrl3;

    /**
     * 浏览次数
     */
    @TableField("view_count")
    private Long viewCount;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;
}