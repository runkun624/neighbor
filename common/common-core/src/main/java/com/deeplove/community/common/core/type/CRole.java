package com.deeplove.community.common.core.type;

public enum CRole {
    /**
     * 子女
     */
    CHILDREN("CHILDREN"),
    /**
     * 父母
     */
    PARENT("PARENT"),
    /**
     * 伴侣
     */
    FRIEND("FRIEND"),
    /**
     * 其他
     */
    OTHER("OTHER");
    private final String role;
    CRole(String role) {
        this.role = role;
    }
}
