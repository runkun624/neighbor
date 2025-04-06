package com.deeplove.neighborhelp.pricing.serivce.api.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 城市最低酬金配置表实体类
 */
@Data
@TableName("price_setting")
public class PriceSetting {

    /**
     * 酬金规则ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 城市编码(关联区划表)
     */
    @TableField("city_code")
    private Integer cityCode;

    /**
     * 最低酬金(单位:分)
     */
    @TableField("min_fee")
    private Integer minFee;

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
