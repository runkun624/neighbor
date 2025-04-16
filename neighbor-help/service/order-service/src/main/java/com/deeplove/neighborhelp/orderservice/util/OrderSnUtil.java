package com.deeplove.neighborhelp.orderservice.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @Author wangxinran1
 * @Date 2025/3/30 11:28
 **/
public class OrderSnUtil {

    /**
     * 基于规则生成订单编号
     * 用户id偏移 + 日期(8位) + 毫秒(3位) + 随机4位
     *
     * @param userId 用户id
     * @return
     */
    public static String getOrderSn(Long userId) {
        StringBuilder sb = new StringBuilder();
        int shiftUserId = toUnsigned6Digits(userId);

        sb.append(shiftUserId);
        LocalDateTime currentDateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
        String dateStr = currentDateTime.format(formatter);
        sb.append(dateStr);
        sb.append(ThreadLocalRandom.current().nextInt(1000, 10000));
        return sb.toString();
    }

    /**
     * 将 long 值转为无符号6位数字（范围 0-999999）
     */
    public static int toUnsigned6Digits(long value) {
        if (value <= 0) {
            // 特殊处理 Long.MIN_VALUE（因为 Math.abs(Long.MIN_VALUE) 会溢出）
            return (int) (Long.MAX_VALUE % 1000000);
        }
        long absValue = Math.abs(value);
        return (int) (absValue % 1000000); // 取模确保最多6位
    }
}
