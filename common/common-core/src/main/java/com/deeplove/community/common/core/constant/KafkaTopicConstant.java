package com.deeplove.community.common.core.constant;

/**
 * @Author wangxinran1
 * @Date 2025/3/31 20:01
 **/
public class KafkaTopicConstant {
    // 订单状态变化
    public static final String ORDER_NOTIFY_TOPIC = "user_order_notify_";
    // 信誉积分
    public static final String USER_CREDIT_NOTIFY_TOPIC = "user_credit_notify_";
    // 爱心积分
    public static final String USER_CHARITY_SCORE_NOTIFY_TOPIC = "user_charity_score_notify_";

    /**
     * 钱包余额不足
     */
    public static final String BALANCE_NOT_ENOUGH_TOPIC = "wallet_event_run_out";

    /**
     * 用户钱包从缓存更新到数据库
     */
    public static final String WALLET_UPDATE_CACHE_TO_DB_TOPIC = "wallet_event_update_cache_to_db";

    /**
     * 用户注册事件
     */
    public static final String USER_REGISTER_TOPIC = "user_event_register";
    /**
     * 用户登录事件
     */
    public static final String USER_EVENT_LOGIN_TOPIC = "user_event_login";
}
