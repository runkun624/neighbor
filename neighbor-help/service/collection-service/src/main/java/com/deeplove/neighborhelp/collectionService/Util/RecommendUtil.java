package com.deeplove.neighborhelp.collectionService.Util;

import cn.dev33.satoken.stp.StpUtil;

public class RecommendUtil {
    public static long getUserId() {
        return Long.parseLong((String) StpUtil.  getLoginId());
    }
}
