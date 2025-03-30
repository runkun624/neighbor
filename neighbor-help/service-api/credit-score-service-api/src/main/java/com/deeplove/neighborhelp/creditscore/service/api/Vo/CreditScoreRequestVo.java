package com.deeplove.neighborhelp.creditscore.service.api.Vo;

import com.deeplove.neighborhelp.creditscore.service.api.enmu.ChangeType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreditScoreRequestVo {
    private Long workerId;
    private Long orderId;
    private ChangeType changeType;
    private Integer changeValue;

}
