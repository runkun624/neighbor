package com.ruoyi.system.api.interfaces.IController;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.api.domain.SysDept;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;

import java.io.IOException;

/**
 * 用户信息
 * :@RequestMapping("/user")
 */
public interface ISysUserController {
    /**
     * 获取用户列表
     */
    @GetMapping("/list")
    TableDataInfo list(SysUser user);


    @PostMapping("/export")
    void export(HttpServletResponse response, SysUser user);

    @PostMapping("/importData")
    AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception;

    @PostMapping("/importTemplate")
    void importTemplate(HttpServletResponse response) throws IOException;

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info/{username}")
    R<LoginUser> info(@PathVariable("username") String username);

    /**
     * 获取用户当前信息byUserId
     */
    @GetMapping("/info/id/{userId}")
    R<LoginUser> infoByUserId(@PathVariable("userId") Long userId);

    /**
     * 注册用户信息
     */
    @PostMapping("/register")
    R<Boolean> register(@RequestBody SysUser sysUser);

    /**
     * 记录用户登录IP地址和登录时间
     */
    @PutMapping("/recordlogin")
    R<Boolean> recordlogin(@RequestBody SysUser sysUser);

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    AjaxResult getInfo();

    /**
     * 根据用户编号获取详细信息
     */
    @GetMapping(value = {"/", "/{userId}"})
    AjaxResult getInfo(@PathVariable(value = "userId", required = false) Long userId);

    /**
     * 新增用户
     */
    @PostMapping
    AjaxResult add(@Validated @RequestBody SysUser user);

    /**
     * 修改用户
     */
    @PutMapping
    AjaxResult edit(@Validated @RequestBody SysUser user);

    /**
     * 删除用户
     */
    @DeleteMapping("/{userIds}")
    AjaxResult remove(@PathVariable Long[] userIds);

    /**
     * 重置密码
     */
    @PutMapping("/resetPwd")
    AjaxResult resetPwd(@RequestBody SysUser user);

    /**
     * 状态修改
     */
    @PutMapping("/changeStatus")
    AjaxResult changeStatus(@RequestBody SysUser user);

    /**
     * 根据用户编号获取授权角色
     */
    @GetMapping("/authRole/{userId}")
    AjaxResult authRole(@PathVariable("userId") Long userId);

    /**
     * 用户授权角色
     */
    @PutMapping("/authRole")
    AjaxResult insertAuthRole(Long userId, Long[] roleIds);

    /**
     * 获取部门树列表
     */
    @GetMapping("/deptTree")
    AjaxResult deptTree(SysDept dept);
}
