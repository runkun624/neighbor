package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通用订单详情类
 *
 **/
@Data
@TableName("`order_old`") // 注意原表名为 SQL 关键字需要反引号
public class CommunityOrderOld extends BaseCommunityOrder {
    @TableField("archive_year")
    private Integer archiveYear;
}