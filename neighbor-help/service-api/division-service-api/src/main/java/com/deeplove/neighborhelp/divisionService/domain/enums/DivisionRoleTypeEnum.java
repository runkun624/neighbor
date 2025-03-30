package com.deeplove.neighborhelp.divisionService.domain.enums;


/**
 * 分账角色类型枚举
 */
public enum DivisionRoleTypeEnum {

    PLATFORM(1, "平台"),
    LOVE_FUND(2, "爱心基金"),
    PARTNER(3, "合伙人"),
    NEIGHBOR_WORKER(4, "邻工");

    private final int code;
    private final String description;

    DivisionRoleTypeEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    // Getters
    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据code获取枚举
     */
    public static DivisionRoleTypeEnum getByCode(int code) {
        for (DivisionRoleTypeEnum type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的分账角色类型编码: " + code);
    }
}