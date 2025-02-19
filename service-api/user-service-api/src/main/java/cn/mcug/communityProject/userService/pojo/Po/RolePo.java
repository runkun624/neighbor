package cn.mcug.communityProject.userService.pojo.Po;

import cn.mcug.communityProject.userService.pojo.Entity.Permission;
import lombok.Data;

import java.util.List;

@Data
public class RolePo {
    Long roleId;
    String roleName;
    List<Permission> permissions;
}
