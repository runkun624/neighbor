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
        long shiftUserId = Long.rotateLeft(userId, String.valueOf(userId).length() / 2);

        sb.append(shiftUserId);
        LocalDateTime currentDateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String dateStr = currentDateTime.format(formatter);
        sb.append(dateStr);
        sb.append(String.format("%09d", currentDateTime.getNano()));
        sb.append(ThreadLocalRandom.current().nextInt(1000, 10000));
        return sb.toString();
    }
}
