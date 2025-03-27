package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.SysUserMapper;
import com.deeplove.neighborhelp.userService.infrastructure.redis.UserRedis;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Repository
@DS("ruoyi")
public class SysUserRepository implements ISysUserRepository {
    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private UserRedis userRedis;

    @Autowired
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

    /**
     * 根据用户信息获取用户资料（不包括用户地址和紧急联系人）
     * @param userId
     * @return
     */
    @Override
    public User getSysUserById(Long userId) {
        Map<Object,Object> profileMap = userRedis.getUserProfile(userId);
        User user = new User();
        if(profileMap==null|| profileMap.isEmpty()){
            user = sysUserMapper.selectById(userId);
            //向redis缓存用户资料
            userRedis.updateUserProfile(user);
            return  user;
        }
        user.setUserId((Long)profileMap.get("userId"));
        user.setSex((String)profileMap.get("phone"));
        user.setAvatar((String)profileMap.get("avatar"));
        user.setRealName((String)profileMap.get("realName"));
        user.setIdNumber((String)profileMap.get("idNumber"));
        return user;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    @Override
    public boolean updateOnly(User user) {
        return sysUserMapper.updateById(user) != 0;
    }

    @Override
    public User getUserSysInfo(Long userId) {
        LoginUser loginUser = remoteUserService.infoByUserId(userId).getData();
        User user = new User();
        user.setUserId(loginUser.getSysUser().getUserId());
        user.setRoleKeys(loginUser.getRoles().stream().toList());
        user.setLoginDate(loginUser.getSysUser().getLoginDate());

        return user;
    }
}
