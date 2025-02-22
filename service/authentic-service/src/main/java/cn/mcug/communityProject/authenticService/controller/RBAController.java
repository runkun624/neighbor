package cn.mcug.communityProject.authenticService.controller;

import cn.mcug.communityProject.authenticService.api.IController.IRBAController;
import cn.mcug.communityProject.authenticService.api.pojo.Permission;
import cn.mcug.communityProject.authenticService.api.pojo.Role;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RBAController implements IRBAController {
    @Override
    public R<Object> createRole(Role role) {
        return null;
    }

    @Override
    public R<Object> updateRole(Role role) {
        return null;
    }

    @Override
    public R<Object> deleteRole(Long id) {
        return null;
    }

    @Override
    public R<List<Role>> getAllRoles() {
        return null;
    }

    @Override
    public R<List<Role>> getUserRoles(Long id) {
        return null;
    }

    @Override
    public R<Object> addRolePermission(Long id, List<String> permissionIds) {
        return null;
    }

    @Override
    public R<Object> updateRolePermission(Long id, List<String> permissionIds) {
        return null;
    }

    @Override
    public R<List<Permission>> getUserPermissions(Long id) {
        return null;
    }

    @Override
    public R<Object> createPermission(Permission permission) {
        return null;
    }

    @Override
    public R<Object> updatePermission(Permission permission) {
        return null;
    }

    @Override
    public R<Object> deletePermission(Long id) {
        return null;
    }

    @Override
    public R<List<Permission>> getAllPermissions() {
        return null;
    }
}
