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
    public ResponseEntity<R> createRole(Role role) {
        return null;
    }

    @Override
    public ResponseEntity<R> updateRole(Role role) {
        return null;
    }

    @Override
    public ResponseEntity<R> deleteRole(Long id) {
        return null;
    }

    @Override
    public ResponseEntity<R<List<Role>>> getAllRoles() {
        return null;
    }

    @Override
    public ResponseEntity<R<List<Role>>> getUserRoles(Long id) {
        return null;
    }

    @Override
    public ResponseEntity<R> addRolePermission(Long id, List<String> permissionIds) {
        return null;
    }

    @Override
    public ResponseEntity<R> updateRolePermission(Long id, List<String> permissionIds) {
        return null;
    }

    @Override
    public ResponseEntity<R<List<Permission>>> getUserPermissions(Long id) {
        return null;
    }

    @Override
    public ResponseEntity<R> createPermission(Permission permission) {
        return null;
    }

    @Override
    public ResponseEntity<R> updatePermission(Permission permission) {
        return null;
    }

    @Override
    public ResponseEntity<R> deletePermission(Long id) {
        return null;
    }

    @Override
    public ResponseEntity<R<List<Permission>>> getAllPermissions() {
        return null;
    }
}
