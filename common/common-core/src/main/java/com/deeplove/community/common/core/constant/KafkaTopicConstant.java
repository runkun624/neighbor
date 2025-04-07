package com.deeplove.community.common.core.constant;

/**
 * @Author wangxinran1
 * @Date 2025/3/31 20:01
 **/
public class KafkaTopicConstant {
    // 订单状态变化
    public static final String ORDER_NOTIFY_TOPIC = "user_order_notify:";
    // 信誉积分
    public static final String USER_CREDIT_NOTIFY_TOPIC = "user_credit_notify:";
    // 爱心积分
    public static final String USER_CHARITY_SCORE_NOTIFY_TOPIC = "user_charity_score_notify:";

    /**
     * 钱包余额不足
     */
    public static final String BALANCE_NOT_ENOUGH_TOPIC = "wallet:event:run-out";

    /**
     * 用户钱包从缓存更新到数据库
     */
    public static final String WALLET_UPDATE_CACHE_TO_DB_TOPIC = "wallet:event:update_cache_to_db";

    /**
     * 用户注册事件
     */
    public static final String USER_REGISTER_TOPIC = "user:event:register";
    /**
     * 用户登录事件
     */
    public static final String USER_EVENT_LOGIN_TOPIC = "user:event:login";
}
