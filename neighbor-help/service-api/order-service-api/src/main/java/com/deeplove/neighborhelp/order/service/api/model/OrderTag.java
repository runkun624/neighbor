package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author wangxinran1
 * @Date 2025/3/25 20:12
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("order_tag")
public class OrderTag {
    /**
     * 唯一主键（雪花ID）
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 订单ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("order_id")
    private Long orderId;

    /**
     * 技能标签ID
     */
    @TableField("tag_id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tagId;

    /**
     * 标签名称（冗余存储）
     */
    @TableField("tag_name")
    private String tagName;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
