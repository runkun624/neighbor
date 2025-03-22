package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.SysUserMapper;
import com.deeplove.neighborhelp.userService.infrastructure.redis.UserRedis;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public class SysUserRepository implements ISysUserRepository {
    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private UserRedis userRedis;

// todo:   @Autowired
    private RemoteUserService remoteUserService;

    @Override
    public User getSysUserByPhone(String phone) {
        return sysUserMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getPhonenumber, phone));
    }

    @Override
    public Long save(User user) {
        sysUserMapper.insertOrUpdate(user);
        userRedis.updateUserProfile(user);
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

    @Override
    public User getUserSysInfo(Long userId) {
        LoginUser loginUser = remoteUserService.infoByUserId(userId).getData();
        User user = new User();
        user.setUserId(loginUser.getUserid());
        user.setRoleKeys(loginUser.getRoles().stream().toList());
        user.setLoginDate(new Date(loginUser.getLoginTime()));
        return user;
    }
}
