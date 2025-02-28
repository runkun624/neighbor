package cn.mcug.communityProject.userService.infrastructure.repository;

import cn.mcug.communityProject.userService.domain.IRepository.ISysUserRepository;
import cn.mcug.communityProject.userService.domain.aggregate.SysUser;
import cn.mcug.communityProject.userService.infrastructure.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class SysUserRepository implements ISysUserRepository {
    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public SysUser getSysUserByPhone(String phone) {
        return null;
    }

    @Override
    public Long save(SysUser sysUser) {
        if (sysUserMapper.updateById(sysUser) == 0) {
            sysUserMapper.insert(sysUser);
        }
        return sysUser.getUserId();
    }

    @Override
    public SysUser getSysUserById(Long userId) {
        SysUser sysUser = sysUserMapper.selectById(userId);
        return sysUser;
    }

    @Override
    public boolean updateOnly(SysUser user) {
        return sysUserMapper.updateById(user) != 0;
    }
}
