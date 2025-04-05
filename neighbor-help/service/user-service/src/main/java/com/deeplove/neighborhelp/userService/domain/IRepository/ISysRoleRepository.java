package com.deeplove.neighborhelp.userService.domain.IRepository;

import com.deeplove.neighborhelp.userService.domain.entity.SysRole;

public interface ISysRoleRepository {

    public SysRole getSysRoleByRoleKey(String roleKey);

}
