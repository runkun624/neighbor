package com.deeplove.neighborhelp.skillservice.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 技能详情表实体类
 */
@Data
@TableName("worker_skill_detail")
public class WorkerSkillDetail {

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 邻工id
     */
    @TableField("worker_id")
    private Long workerId;

    /**
     * 标签id，关联skill_tag.id
     */
    @TableField("tag_id")
    private Long tagId;

    /**
     * 标签名称，关联skill_tag.tag_name
     */
    @TableField("tag_name")
    private String tagName;

    /**
     * 技能描述
     */
    private String description;


    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}