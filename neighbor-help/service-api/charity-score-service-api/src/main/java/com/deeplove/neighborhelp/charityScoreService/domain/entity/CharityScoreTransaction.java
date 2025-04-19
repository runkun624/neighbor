package com.deeplove.neighborhelp.charityScoreService.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CharityScoreTransaction {

    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("id")
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("to_user_id")
    private Long toUserId;

    @TableField("score")
    private Integer score;

    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("order_id")
    private Long orderId;

    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("from_user_id")
    private Long fromUserId; // NULL表示系统分发

    @TableField("create_time")
    private Timestamp createTime;

    @TableField("update_time")
    private Timestamp updateTime;
}
