package com.deeplove.community.common.core.type;

import lombok.Getter;

import java.util.Locale;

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
    OrderStatus(int status, String desc)
    {
        this.status = status;
        this.description = desc;
    }

    /**
     * 获取status
     *
     * @param status
     * @return
     */
    public static OrderStatus getOrderStatus(String status) {
        for (OrderStatus orderStatus : OrderStatus.values()) {
            if (orderStatus.name().toLowerCase(Locale.ROOT).equals(status)) {
                return orderStatus;
            }
        }
        return null;
    }

    public static boolean isInCountState(Integer status) {
        if (status == null) {
            return false;
        }

        return status == OrderStatus.PUBLISHED.getStatus() || status == OrderStatus.CANCELED.getStatus() ||
                status == OrderStatus.ACCEPTED.getStatus() || status == OrderStatus.STARTED.getStatus();
    }
}
