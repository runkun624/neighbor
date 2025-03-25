package com.deeplove.community.common.core.type;

public enum CRole {
    CHILDREN("CHILDREN"),
    PARENT("PARENT"),
    FRIEND("FRIEND"),
    OTHER("OTHER");
    private final String role;
    CRole(String role) {
        this.role = role;
    }
}
