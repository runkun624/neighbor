package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRoleRepository;
import com.deeplove.neighborhelp.userService.domain.entity.SysUserRole;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysUserRoleRepository implements ISysUserRoleRepository {

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;
    @Override
    public void save(SysUserRole sysUserRole) {
        sysUserRoleMapper.insert(sysUserRole);

    }
    @Override
    public List<SysUserRole> getSysUserRoleList(Long userId) {
        return sysUserRoleMapper.selectList(Wrappers.<SysUserRole>lambdaQuery()
                .eq(SysUserRole::getUserId, userId));
    }

}
