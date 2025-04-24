package com.deeplove.neighborhelp.balanceService.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deeplove.community.common.core.type.TransactionType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@EqualsAndHashCode(callSuper = false) /* 目前设置为false，即比较对象时不会比较父类的内容 */
@Getter
@Setter
@TableName(value = "user_wallet_transaction")
public class TransactionRecord {
    @TableId
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id; // 变动记录id

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long walletId; // 用户id
    private long money; // 变动金额
    private TransactionType type; // 变动类型
    private String description; // 变动描述

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long relatedUserId; // 变动来源用户id

    @TableField(exist = false)
    private String relatedUserName;

    @TableField(exist = false)
    private String relatedUserAvatar;

    @TableField(exist = false)
    private String skillTag;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long orderId; // 变动来源订单id

    /**
     * 收入流水中，income类型(除了充值)的不实时同步到balance中，每日跑批进行同步
     */
    private boolean synced; // 是否已同步到余额
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date syncTime; // 同步时间

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
