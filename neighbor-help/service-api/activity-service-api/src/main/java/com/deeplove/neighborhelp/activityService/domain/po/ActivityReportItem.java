package com.deeplove.neighborhelp.activityService.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

/**
 * <p>
 * 活动简报记录表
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
@TableName("activity_report_item")
@ApiModel(value="ActivityReportItem对象", description="活动简报记录表")
public class ActivityReportItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "简报ID")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "关联活动ID")
    private Long activityId;

    @ApiModelProperty(value = "记录时间")
    private LocalDateTime recordTime;

    @ApiModelProperty(value = "简报类型")
    private String type;

    @ApiModelProperty(value = "附件1(URL)")
    private String attachment1;

    @ApiModelProperty(value = "附件2")
    private String attachment2;

    @ApiModelProperty(value = "附件3")
    private String attachment3;

    @ApiModelProperty(value = "附件4")
    private String attachment4;

    @ApiModelProperty(value = "附件5")
    private String attachment5;

    @ApiModelProperty(value = "附件6")
    private String attachment6;

    @ApiModelProperty(value = "简报内容")
    private String description;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;
    // 合并附件字段到 List
    public List<String> getAttachmentUrls() {
        List<String> urls = new ArrayList<>();
        if (StringUtils.isNotBlank(attachment1)) {
            urls.add(attachment1);
        }
        if (StringUtils.isNotBlank(attachment2)) {
            urls.add(attachment2);
        }
        if (StringUtils.isNotBlank(attachment3)) {
            urls.add(attachment3);
        }
        if (StringUtils.isNotBlank(attachment4)) {
            urls.add(attachment4);
        }
        if (StringUtils.isNotBlank(attachment5)) {
            urls.add(attachment5);
        }
        if (StringUtils.isNotBlank(attachment6)) {
            urls.add(attachment6);
        }
        return urls;
    }

}
