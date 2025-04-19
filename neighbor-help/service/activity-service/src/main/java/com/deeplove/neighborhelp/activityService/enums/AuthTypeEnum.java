package com.deeplove.neighborhelp.activityService.enums;

import lombok.Getter;

@Getter
public enum AuthTypeEnum {
    SOCIAL_ORGANIZATION("social_organization", "社会组织/社区"),
    LOVE_ORGANIZATION("love_organization","爱心组织/企业");

    private final String authType;
    private final String description;

    AuthTypeEnum(String authType, String description) {
        this.authType = authType;
        this.description = description;
    }

}
