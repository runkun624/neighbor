package com.deeplove.neighborhelp.userService.domain.IRepository;

import com.deeplove.neighborhelp.userService.domain.entity.SysRole;
import com.deeplove.neighborhelp.userService.domain.entity.SysUserRole;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;


public interface ISysUserRoleRepository {
    public void save(SysUserRole sysUserRole);


    public List<SysUserRole> getSysUserRoleList(Long userId);
}
