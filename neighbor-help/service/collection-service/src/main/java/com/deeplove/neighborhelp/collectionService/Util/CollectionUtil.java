package com.deeplove.neighborhelp.collectionService.Util;

import cn.dev33.satoken.stp.StpUtil;

public class CollectionUtil {
    public static long getUserId() {
        return Long.parseLong((String) StpUtil.  getLoginId());
    }
}
