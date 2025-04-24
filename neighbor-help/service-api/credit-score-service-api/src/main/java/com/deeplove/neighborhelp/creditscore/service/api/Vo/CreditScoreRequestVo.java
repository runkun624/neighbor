package com.deeplove.neighborhelp.creditscore.service.api.Vo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.deeplove.neighborhelp.creditscore.service.api.enmu.ChangeType;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CreditScoreRequestVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long workerId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;
    private ChangeType changeType;
    private Integer changeValue;

}
