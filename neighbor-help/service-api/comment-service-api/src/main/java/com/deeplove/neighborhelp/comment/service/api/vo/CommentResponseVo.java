package com.deeplove.neighborhelp.comment.service.api.vo;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentResponseVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long workerId;

    private String userName;
    private String avatar;

    private String nickName;
    private String realName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;

    private Integer efficiencyScore;

    private Integer qualityScore;

    private Integer costEffectiveScore;

    private String description;

    private String attachment1;

    private String attachment2;

    private String attachment3;

    private String attachment4;

    private String attachment5;

    private String attachment6;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

   private List<TagVo> tags;

}
