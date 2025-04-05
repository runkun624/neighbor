package com.deeplove.community.common.core.utils;

/**
 * 类型转换工具类
 **/
public class NumberParseUtils {

    /**
     * 默认返回0
     *
     * @param str
     * @param defaultValue 默认值
     * @return
     */
    public static double parseDouble(String str, double defaultValue) {
        try {
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 默认返回0
     *
     * @param str
     * @return
     */
    public static double parseDouble(String str) {
        return parseDouble(str, 0.0);
    }
}
