package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.enums.UserStatus;
import com.deeplove.neighborhelp.userService.domain.service.RoleService;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.SysUserMapper;
import com.deeplove.neighborhelp.userService.infrastructure.redis.UserRedis;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;

@Repository
@Slf4j
public class SysUserRepository implements ISysUserRepository {
    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private UserRedis userRedis;

    @Autowired
    private RoleService roleService;

    @Autowired
    IFileClient remoteFileService;

    @Override
    public User getSysUserByPhone(String phone) {
        User user=sysUserMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getPhonenumber, phone)
                .eq(User::getStatus, UserStatus.OK.getCode()));
        if(user==null){
            log.info("手机号为{}的用户不存在",phone);
            return null;
        }
        user.setRoleKeys(roleService.getUserRoleByUserId(user.getUserId()));
        return user;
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
        User user ;
        if(profileMap==null|| profileMap.isEmpty()){
            user = sysUserMapper.selectById(userId);
            if(user==null){
                log.info("用户id为{}的用户不存在",userId);
                return null;
            }
            //获取用户在线头像地址
            if(user.getAvatar()!=null&&!user.getAvatar().isEmpty()){
                String httpAvatar=remoteFileService.getPhotoUrl(user.getAvatar(),user.getUserId().toString()).getData();
                user.setHttpavatar(httpAvatar);
            }
            //向redis缓存用户资料
            userRedis.updateUserProfile(user);
            return  user;
        }
        user = new User();
        user.setUserId((Long)profileMap.get("userId"));
        user.setPhonenumber((String)profileMap.get("phone"));
        user.setSex((String)profileMap.get("sex"));
        user.setBirthday((Date) profileMap.get("birthday"));
        user.setHttpavatar((String)profileMap.get("httpAvatar"));
        user.setAvatar((String)profileMap.get("avatar"));
        user.setRealName((String)profileMap.get("realName"));
        user.setIdNumber((String)profileMap.get("idNumber"));
        user.setRemark((String)profileMap.get("remark"));
        return user;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    @Override
    public boolean updateOnly(User user) {
        return sysUserMapper.updateById(user) != 0;
    }

    @Override
    public User getUserSysInfo(Long userId) {
        User user = sysUserMapper.selectById(userId);
        user.setRoleKeys(roleService.getUserRoleByUserId(userId));
        return user;
    }

    /**
     * 直接访问数据库
     * @param userId
     * @return
     */
    @Override
    public User getUser(Long userId) {
        return sysUserMapper.selectById(userId);
    }

}
