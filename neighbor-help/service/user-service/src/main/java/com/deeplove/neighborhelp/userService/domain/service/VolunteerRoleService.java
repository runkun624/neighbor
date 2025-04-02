package com.deeplove.neighborhelp.userService.domain.service;

import com.deeplove.neighborhelp.userService.domain.IRepository.ISysRoleRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRoleRepository;
import com.deeplove.neighborhelp.userService.domain.entity.SysRole;
import com.deeplove.neighborhelp.userService.domain.entity.SysUserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VolunteerRoleService {
    @Autowired
    private ISysRoleRepository sysRoleRepository;
    @Autowired
    private ISysUserRoleRepository sysUserRoleRepository;

    public void saveVolunteerRole(Long userId,String roleKey){
        SysRole sysRole =sysRoleRepository.getSysRoleByRoleKey(roleKey);
        SysUserRole sysUserRole=new SysUserRole();
        sysUserRole.setRoleId(sysRole.getRoleId());
        sysUserRole.setUserId(userId);
    }

}
