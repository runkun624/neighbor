package cn.mcug.communityProject.userService.domain.IRepository;

import cn.mcug.communityProject.userService.domain.aggregate.SysUser;

public interface ISysUserRepository {
    SysUser getSysUserByPhone(String phone);

    Long save(SysUser sysUser);

    SysUser getSysUserById(Long userId);

    boolean updateOnly(SysUser user);
}
