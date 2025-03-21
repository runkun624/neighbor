package cn.mcug.communityProject.userService.infrastructure.repository;

import cn.mcug.communityProject.userService.domain.IRepository.ISysUserRepository;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.userService.infrastructure.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class SysUserRepository implements ISysUserRepository {
    @Autowired
    private SysUserMapper sysUserMapper;

    String redis;

    @Override
    public User getSysUserByPhone(String phone) {
        return null;
    }

    @Override
    public Long save(User user) {
        if (sysUserMapper.updateById(user) == 0) {
            sysUserMapper.insert(user);
        }
        sysUserMapper.insertOrUpdate(user);
        return user.getUserId();
    }

    @Override
    public User getSysUserById(Long userId) {

        User user = sysUserMapper.selectById(userId);
        return user;
    }

    @Override
    public boolean updateOnly(User user) {
        return sysUserMapper.updateById(user) != 0;
    }
}
