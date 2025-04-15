package com.deeplove.neighborhelp.skillService.domain.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.Version;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * <p>
 * 技能详情表
 * </p>
 *
 * @author 邹璞
 * @since 2025-04-03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("worker_skill_detail")
@ApiModel(value="WorkerSkillDetail对象", description="技能详情表")
@Builder
public class WorkerSkillDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "邻工id")
    private Long workerId;

    @ApiModelProperty(value = "标签id，关联skill_tag.id")
    private Long tagId;

    @ApiModelProperty(value = "标签名称，关联skill_tag.tag_name")
    private String tagName;

    @ApiModelProperty(value = "技能描述")
    private String description;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.UPDATE)
    @ApiModelProperty(value = "修改时间")
    private LocalDateTime updateTime;

    @ApiModelProperty(value = "乐观锁字段")
    @Version
    @TableField(fill = FieldFill.INSERT)
    private Integer version;
}
