package com.deeplove.neighborhelp.recommendService.util;

import cn.dev33.satoken.stp.StpUtil;

public class RecommentUtil {
    public static long getUserId() {
        return Long.parseLong(StpUtil.getLoginId().toString());
    }
}
