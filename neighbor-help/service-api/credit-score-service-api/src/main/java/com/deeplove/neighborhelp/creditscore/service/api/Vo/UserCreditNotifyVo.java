package com.deeplove.neighborhelp.creditscore.service.api.Vo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.deeplove.neighborhelp.creditscore.service.api.enmu.ChangeType;
import lombok.Data;

@Data
public class UserCreditNotifyVo {
    @JSONField(name = "orderId")
    private Long orderId;
    @JSONField(name = "userId")
    private Long userId;
    @JSONField(name = "score")
    private Integer score;
    @JSONField(name = "change_type")
    private ChangeType changeType;
}
