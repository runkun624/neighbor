package com.deeplove.neighborhelp.creditscore.service.api.Vo;

import com.deeplove.community.common.core.type.UserCreditNotifyEvent;
import com.deeplove.neighborhelp.creditscore.service.api.enmu.ChangeType;
import lombok.Data;

@Data
public class UserCreditNotifyVo {
    private Long orderId;
    private Long userId;
    private Integer score;
    private ChangeType changeType;
}
