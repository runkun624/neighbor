package cn.mcug.communityProject.authentic.sdk.component;

import cn.dev33.satoken.stp.StpInterface;
import cn.mcug.communityProject.authenticService.api.feign.IRBAClient;
import cn.mcug.communityProject.authenticService.api.pojo.Permission;
import cn.mcug.communityProject.authenticService.api.pojo.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {

    @Autowired
    IRBAClient rbacClient;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        List<Permission> permissions = rbacClient.getUserPermissions((long) loginId).getBody().getData();
        if (permissions != null) {
            return permissions.stream().map(Permission::getPermissionId).toList();
        }
        return null;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<Role> roles = rbacClient.getUserRoles((long) loginId).getBody().getData();
        if (roles != null) {
            return roles.stream().map(Role::getRoleId).toList();
        }
        return null;
    }
}
