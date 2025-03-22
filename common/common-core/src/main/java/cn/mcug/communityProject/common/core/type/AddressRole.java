package cn.mcug.communityProject.common.core.type;

import lombok.Getter;

@Getter
public enum AddressRole {
    OWNER("OWNER"),
    RENTER("RENTER");
    private final String role;

    AddressRole(String role) {
        this.role = role;
    }
}
