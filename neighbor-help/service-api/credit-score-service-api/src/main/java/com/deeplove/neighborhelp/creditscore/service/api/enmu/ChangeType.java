package com.deeplove.neighborhelp.creditscore.service.api.enmu;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum ChangeType {
    ORDER_COMPLETE("order_complete"),
    ORDER_CANCEL("order_cancel"),
    POSITIVE_REVIEW("positive_review"),
    NEGATIVE_REVIEW("negative_review"),
    PENALTY("penalty"),
    REWARD("reward");

    @EnumValue // 让 MyBatis-Plus 识别此枚举，并存储/读取字符串
    private final String type;

    ChangeType(String type) {
        this.type = type;
    }

    public static int getValue(ChangeType changeType) {
        switch (changeType) {
            case ORDER_COMPLETE:
            case POSITIVE_REVIEW:
            case REWARD:
                return 1;
            default:
                return -1;
        }
    }
}
