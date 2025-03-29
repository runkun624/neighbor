package com.deeplove.neighborhelp.chatroomService.enums;


import java.util.Map;

public enum ApiUrlEnum {
    ACCOUNT_IMPORT("v4/im_open_login_svc/account_import");

    private final String path;

    // 存储不同地区对应的域名
    private static final String CHINA = "console.tim.qq.com";
    private static final String SINGAPORE = "adminapisgp.im.qcloud.com";
    private static final String SEOUL = "adminapikr.im.qcloud.com";
    private static final String FRANKFURT = "adminapiger.im.qcloud.com";
    private static final String SILICON_VALLEY = "adminapiusa.im.qcloud.com";
    private static final String JAKARTA = "adminapiidn.im.qcloud.com";

    ApiUrlEnum(String path) {
        this.path = path;
    }

    // 获取不同国家/地区的域名
    public String getDomain(String region) {
        switch (region.toLowerCase()) {
            case "china":
                return CHINA;
            case "singapore":
                return SINGAPORE;
            case "seoul":
                return SEOUL;
            case "frankfurt":
                return FRANKFURT;
            case "siliconvalley":
                return SILICON_VALLEY;
            case "jakarta":
                return JAKARTA;
            default:
                throw new IllegalArgumentException("Unknown region: " + region);
        }
    }

    // 根据传入的参数生成完整的 URL
    public String getUrl(String region, Map<String, String> params) {
        StringBuilder url = new StringBuilder("https://" + getDomain(region) + "/" + path + "?");

        params.forEach((key, value) -> url.append(key).append("=").append(value).append("&"));

        // 去除最后多余的 `&`
        return url.substring(0, url.length() - 1);
    }
}
