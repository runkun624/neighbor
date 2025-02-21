package cn.mcug.communityProject.authenticService.api.IController;

import cn.mcug.communityProject.authenticService.api.pojo.Permission;
import cn.mcug.communityProject.authenticService.api.pojo.Role;
import cn.mcug.communityProject.utils.R;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface IRBAController {

    String PUBLIC_API_PREFIX = "/rbac";

    /**
     * 创建角色
     *
     * @param role 角色信息
     * @return 操作响应
     **/
    @PostMapping(PUBLIC_API_PREFIX + "/role")
    ResponseEntity<R> createRole(@RequestBody Role role);

    /**
     * 修改角色信息
     * 不可修改id
     *
     * @param role 角色信息
     * @return 操作响应
     **/
    @PutMapping(PUBLIC_API_PREFIX + "/role")
    ResponseEntity<R> updateRole(@RequestBody Role role);

    /**
     * 删除角色
     * 删除角色之前，需要判断该角色是否被其他用户引用，如果被引用则不允许删除
     *
     * @param id 角色id
     * @return 操作响应
     **/
    @DeleteMapping(PUBLIC_API_PREFIX + "/role/{id}")
    ResponseEntity<R> deleteRole(@PathVariable Long id);

    /**
     * 获取所有角色
     *
     * @return 角色列表
     */
    @GetMapping(PUBLIC_API_PREFIX + "/role")
    ResponseEntity<R<List<Role>>> getAllRoles();

    /**
     * 根据id获取该用户角色
     *
     * @param id 用户id
     * @return 角色列表
     */
    @GetMapping(PUBLIC_API_PREFIX + "/user/{id}/role")
    ResponseEntity<R<List<Role>>> getUserRoles(@PathVariable Long id);

    /**
     * 为角色添加权限
     *
     * @param id            角色id
     * @param permissionIds 权限id
     * @return 操作响应
     */
    @PostMapping(PUBLIC_API_PREFIX + "/role/{id}/permission")
    ResponseEntity<R> addRolePermission(@PathVariable Long id, @RequestBody List<String> permissionIds);

    /**
     * 修改角色权限
     *
     * @param id            角色id
     * @param permissionIds 权限id
     * @return 操作响应
     */
    @PutMapping(PUBLIC_API_PREFIX + "/role/{id}/permission")
    ResponseEntity<R> updateRolePermission(@PathVariable Long id, @RequestBody List<String> permissionIds);

    /**
     * 根据id获取用户权限
     *
     * @param id 用户id
     * @return 权限列表
     */
    @GetMapping(PUBLIC_API_PREFIX + "/user/{id}/permission")
    ResponseEntity<R<List<Permission>>> getUserPermissions(@PathVariable Long id);

    /**
     * 创建权限
     *
     * @param permission 权限信息
     * @return 操作响应
     **/
    @PostMapping(PUBLIC_API_PREFIX + "/permission")
    ResponseEntity<R> createPermission(@RequestBody Permission permission);

    /**
     * 修改权限信息
     * 不可修改id
     *
     * @param permission 权限信息
     * @return 操作响应
     **/
    @PutMapping(PUBLIC_API_PREFIX + "/permission")
    ResponseEntity<R> updatePermission(@RequestBody Permission permission);

    /**
     * 删除权限
     * 删除权限之前，需要判断该权限是否被其他角色引用，如果被引用则不允许删除
     *
     * @param id 权限id
     * @return 操作响应
     */
    @DeleteMapping(PUBLIC_API_PREFIX + "/permission/{id}")
    ResponseEntity<R> deletePermission(@PathVariable Long id);

    /**
     * 获取所有权限
     *
     * @return 权限列表
     */
    @GetMapping(PUBLIC_API_PREFIX + "/permission")
    ResponseEntity<R<List<Permission>>> getAllPermissions();
}
