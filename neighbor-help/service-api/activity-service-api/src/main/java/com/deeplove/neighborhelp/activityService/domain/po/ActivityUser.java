package com.deeplove.neighborhelp.activityService.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * <p>
 * 活动参与人员表
 * </p>
 *
 * @author 邹璞
 * @since 2025-03-25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("activity_user")
@ApiModel(value="ActivityUser对象", description="活动参与人员表")
public class ActivityUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private Long id;

    @ApiModelProperty(value = "关联活动ID")
    private Long activityId;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "身份角色ID(关联sys_role.id)")
    private Long roleId;

    @ApiModelProperty(value = "身份角色名称")
    private String roleName;

    @ApiModelProperty(value = "参与状态(registered/checked_in")
    private String userStatus;

    @ApiModelProperty(value = "签到时间")
    private LocalDateTime checkinTime;

    @ApiModelProperty(value = "用户评价")
    private String comment;

    @ApiModelProperty(value = "改进建议")
    private String suggestion;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;


}
