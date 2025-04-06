package com.deeplove.neighborhelp.skillService.domain.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * <p>
 * 技能排班表
 * </p>
 *
 * @author 邹璞
 * @since 2025-04-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("worker_skill_schedule")
@ApiModel(value="WorkerSkillSchedule对象", description="技能排班表")
//@TableUniqueConstraint(columnNames = {"skill_id", "day_of_work","work_start_time","work_end_time"})
public class WorkerSkillSchedule implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "技能ID，关联 worker_skill_details.id")
    private Long skillId;

    @ApiModelProperty(value = "技能工作周期（周一至周日）")
    private String dayOfWork;

    @JsonFormat(pattern = "HH:mm")
    @ApiModelProperty(value = "工作开始时间")
    private LocalTime workStartTime;

    @JsonFormat(pattern = "HH:mm")
    @ApiModelProperty(value = "工作结束时间")
    private LocalTime workEndTime;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.UPDATE)
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    @Version // 乐观锁字段
    private Integer version;
}
