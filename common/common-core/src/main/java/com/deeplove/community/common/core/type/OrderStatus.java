package com.deeplove.community.common.core.type;

import lombok.Getter;

@Getter
public enum OrderStatus {
    PUBLISHED(1, "已发布"),
    CANCELED(2, "已取消"),
    ACCEPTED(3, "已接单"),
    STARTED(4, "已开始"),
    ENDED(5, "已完成"),
    FINISHED(6, "已结束");
    private final int status;
    private final String description;
    OrderStatus(int status, String desc )
    {
        this.status = status;
        this.description = desc;
    }
}
