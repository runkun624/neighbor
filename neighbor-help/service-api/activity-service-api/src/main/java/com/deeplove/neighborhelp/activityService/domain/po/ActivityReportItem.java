package com.deeplove.neighborhelp.activityService.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.deeplove.neighborhelp.activityService.interfaces.Attachment;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import javax.xml.bind.annotation.XmlAttachmentRef;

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

    @Attachment
    @ApiModelProperty(value = "附件1(URL)")
    private String attachment1;

    @Attachment
    @ApiModelProperty(value = "附件2")
    private String attachment2;

    @Attachment
    @ApiModelProperty(value = "附件3")
    private String attachment3;

    @Attachment
    @ApiModelProperty(value = "附件4")
    private String attachment4;

    @Attachment
    @ApiModelProperty(value = "附件5")
    private String attachment5;

    @Attachment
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
        return Arrays.stream(this.getClass().getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(Attachment.class))
                .map(f -> {
                    try {
                        f.setAccessible(true);
                        return (String) f.get(this);
                    } catch (IllegalAccessException e) {
                        return null;
                    }
                })
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
    }
}
