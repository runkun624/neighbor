package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysRoleRepository;
import com.deeplove.neighborhelp.userService.domain.entity.SysRole;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysRoleRepository implements ISysRoleRepository {
    @Autowired
    private SysRoleMapper sysRoleMapper;


    @Override
    public SysRole getSysRoleByRoleKey(String roleKey) {
        return sysRoleMapper.selectRoleByRoleKey(roleKey);
    }

    @Override
    public List<String> selectRoleKeysByRoleIds(List<Long> roleIds) {
        return sysRoleMapper.selectRoleKeysByRoleIds(roleIds);
    }


}
