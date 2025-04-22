package com.deeplove.neighborhelp.userService.domain.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysRoleRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRoleRepository;
import com.deeplove.neighborhelp.userService.domain.entity.SysRole;
import com.deeplove.neighborhelp.userService.domain.entity.SysUserRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class RoleService {
    @Autowired
    private ISysRoleRepository sysRoleRepository;
    @Autowired
    private ISysUserRoleRepository sysUserRoleRepository;

    /**
     * 获取用户角色列表
     * @param userId
     */
    @DS("master")
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public List<String> getUserRoleByUserId(Long userId){
        //获取该用户所有的用户角色关系
        List<SysUserRole> sysUserRoleList=sysUserRoleRepository.getSysUserRoleList(userId);
        List<Long> roleIds=new ArrayList<>();
        for(SysUserRole sysUserRole: sysUserRoleList){
            roleIds.add(sysUserRole.getRoleId());
        }
        if(roleIds.isEmpty()||roleIds==null){
            log.error("user-role-error","该用户的用户角色为空！");
            return null;
        }
        //获取所有角色值
        List<String> roleKeys=sysRoleRepository.selectRoleKeysByRoleIds(roleIds);
        return roleKeys;
    }

    /**
     * 保存用户角色
     * @param userId
     * @param roleKey
     */
    @DS("master")
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public boolean saveVolunteerRole(Long userId,String roleKey){
        try {
            SysRole sysRole =sysRoleRepository.getSysRoleByRoleKey(roleKey);
            if(sysRole==null){
                log.error("user-role-error","该角色不存在！");
                return false;
            }
            SysUserRole sysUserRole=new SysUserRole();
            sysUserRole.setRoleId(sysRole.getRoleId());
            sysUserRole.setUserId(userId);
            sysUserRoleRepository.save(sysUserRole);
            return true;
        }catch (Exception e){
            log.error("user-role-error","保存用户角色失败！");
            return false;
        }
    }
}
