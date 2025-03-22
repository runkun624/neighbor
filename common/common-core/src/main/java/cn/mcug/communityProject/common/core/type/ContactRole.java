package cn.mcug.communityProject.common.core.type;

public enum ContactRole {
    CHILDREN("CHILDREN"),
    PARENT("PARENT"),
    FRIEND("FRIEND"),
    OTHER("OTHER");
    private final String role;
    ContactRole(String role) {
        this.role = role;
    }
}
