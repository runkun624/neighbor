package com.deeplove.neighborhelp.userService.domain.IRepository;

import com.deeplove.neighborhelp.userService.domain.entity.SysRole;

import java.util.List;

public interface ISysRoleRepository {

    public SysRole getSysRoleByRoleKey(String roleKey);

    public List<String> selectRoleKeysByRoleIds(List<Long> roleIds);
}
