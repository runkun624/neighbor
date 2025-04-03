package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysRoleRepository;
import com.deeplove.neighborhelp.userService.domain.entity.SysRole;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
@DS("ruoyi")
public class SysRoleRepository implements ISysRoleRepository {
    @Autowired
    private SysRoleMapper sysRoleMapper;


    @Override
    public SysRole getSysRoleByRoleKey(String roleKey) {
        return sysRoleMapper.selectRoleByRoleKey(roleKey);
    }
}
