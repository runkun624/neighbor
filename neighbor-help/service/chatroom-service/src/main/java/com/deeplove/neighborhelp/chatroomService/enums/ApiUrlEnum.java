package com.deeplove.neighborhelp.chatroomService.enums;


import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public enum ApiUrlEnum {
    ACCOUNT_IMPORT("v4/im_open_login_svc/account_import"),
    ORDER_STATUS_MESSAGE("v4/openim/sendmsg");

    private final String path;

    ApiUrlEnum(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }

    // 区域域名映射
    private static final Map<String, String> REGION_DOMAIN_MAP = new HashMap<>();
    static {
        REGION_DOMAIN_MAP.put("china", "console.tim.qq.com");
        REGION_DOMAIN_MAP.put("singapore", "adminapisgp.im.qcloud.com");
        REGION_DOMAIN_MAP.put("seoul", "adminapikr.im.qcloud.com");
        REGION_DOMAIN_MAP.put("frankfurt", "adminapiger.im.qcloud.com");
        REGION_DOMAIN_MAP.put("siliconvalley", "adminapiusa.im.qcloud.com");
        REGION_DOMAIN_MAP.put("jakarta", "adminapiidn.im.qcloud.com");
    }

    public String getDomain(String region) {
        String domain = REGION_DOMAIN_MAP.get(region.toLowerCase());
        if (domain == null) {
            throw new IllegalArgumentException("Unknown region: " + region);
        }
        return domain;
    }

    public String getUrl(String region, Map<String, String> params) {
        StringBuilder url = new StringBuilder("https://")
                .append(getDomain(region))
                .append("/")
                .append(path)
                .append("?");

        params.forEach((key, value) -> url.append(key).append("=").append(value).append("&"));

        // 移除最后一个多余的 &
        return url.substring(0, url.length() - 1);
    }

//    // 可选：简化参数构建 URL
//    public String buildUrl(String region, String sdkAppId, String identifier, String userSig, String random) {
//        Map<String, String> params = new LinkedHashMap<>();
//        params.put("sdkappid", sdkAppId);
//        params.put("identifier", identifier);
//        params.put("usersig", userSig);
//        params.put("random", random);
//        params.put("contenttype", "json");
//        return getUrl(region, params);
//    }
}

