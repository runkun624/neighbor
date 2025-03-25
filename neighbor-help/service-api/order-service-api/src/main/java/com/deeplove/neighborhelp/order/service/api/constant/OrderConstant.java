package com.deeplove.neighborhelp.order.service.api.constant;

/**
 * 常量定义
 **/
public class OrderConstant {
    public static final String ORDER_DETAIL_REDIS_PREFIX = "orders_detail:";
    public static final String ORDER_REDIS_LOCK = "orders_lock:";
    public static final String ORDER_KAFKA_NOTIFY_TOPIC = "user_order_notify:";

    public static final int GEO_HASH_LENGTH = 12;
}
