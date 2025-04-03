package com.deeplove.neighborhelp.userService.domain.enums;

import lombok.Getter;

@Getter
public enum UserRole {
    USER("普通用户", "user"),
    WORKER("社工", "worker");

    private final String roleName;
    private final String roleKey;

    UserRole(String roleName, String roleKey)
    {
        this.roleName = roleName;
        this.roleKey = roleKey;
    }
}
