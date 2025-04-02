package com.deeplove.neighborhelp.fileService.utils;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class UniqueOrderNumberGenerator {
    // 递增序列，确保同一毫秒下的唯一性
    private static final AtomicInteger atomicCounter = new AtomicInteger(0);

    // 假设userId最大长度为8，如果不足则在其后填充'0'
    private static final int USER_ID_LENGTH = 8;

    //最大长度
    private static final int MAX_LENGTH = 26;

    public static String generateOrderNumber(Long userId) {
//        // 格式化当前时间戳为毫秒级（14位）
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
//        String timeStamp = sdf.format(new Date());
//
//        // 确保userId长度为USER_ID_LENGTH，不足则填充'0'
//        String userIdString = String.format("%0" + USER_ID_LENGTH + "d", userId);
//
//        // 获取4位递增序列并确保不超过9999
//        int incrementValue = atomicCounter.getAndIncrement() % 10000;
//        String incrementPart = String.format("%04d", incrementValue);
//
//
//        // 组合时间戳、userId、递增序列
//        return timeStamp + userIdString + incrementPart;

        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid.substring(0, 26); //只取UUID的前26位
    }
}
