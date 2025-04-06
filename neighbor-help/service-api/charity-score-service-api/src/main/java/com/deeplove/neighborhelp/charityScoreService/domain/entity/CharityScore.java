package com.deeplove.neighborhelp.charityScoreService.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CharityScore {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer score;

    private Date createTime;

    private Date updateTime;
}

