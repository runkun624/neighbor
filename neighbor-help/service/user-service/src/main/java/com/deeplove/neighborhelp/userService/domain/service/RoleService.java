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

@Service
public class VolunteerRoleService {
    @Autowired
    private ISysRoleRepository sysRoleRepository;
    @Autowired
    private ISysUserRoleRepository sysUserRoleRepository;

    @DS("master")
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public void saveVolunteerRole(Long userId,String roleKey){
        SysRole sysRole =sysRoleRepository.getSysRoleByRoleKey(roleKey);
        SysUserRole sysUserRole=new SysUserRole();
        sysUserRole.setRoleId(sysRole.getRoleId());
        sysUserRole.setUserId(userId);
        sysUserRoleRepository.save(sysUserRole);
    }

}
