package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRoleRepository;
import com.deeplove.neighborhelp.userService.domain.entity.SysUserRole;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
@DS("ruoyi")
public class SysUserRoleRepository implements ISysUserRoleRepository {

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;
    @Override
    public void save(SysUserRole sysUserRole) {
        sysUserRoleMapper.insert(sysUserRole);

    }
}
