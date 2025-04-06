package com.deeplove.neighborhelp.charityScoreService.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
    private Long id;

    private Long toUserId;

    private Integer score;

    private Long orderId;

    private Long fromUserId; // NULL表示系统分发

    private Timestamp createTime;

    private Timestamp updateTime;
}
