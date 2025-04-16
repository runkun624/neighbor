package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.enums.UserStatus;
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
    private RemoteUserService remoteUserService;

    @Autowired
    IFileClient remoteFileService;

    @Override
    public User getSysUserByPhone(String phone) {
        User user=sysUserMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getPhonenumber, phone)
                .eq(User::getStatus, UserStatus.OK.getCode()));
        if(user==null){
            return null;
        }
        //多次请求提高健壮性
        for(int i=0;i<5;i++){
            LoginUser loginUser = getLoginUser(user);
            if(loginUser!=null){
                user.setRoleKeys(loginUser.getRoles().stream().toList());
                return user;
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                log.error("redis-sleepException",e);
            }
        }
        return user;
    }

    private LoginUser getLoginUser(User user) {
        try{
            LoginUser loginUser = remoteUserService.infoByUserId(user.getUserId()).getData();
            return loginUser;
        }catch (Exception e){
            log.error("ruoyi-system-error",e);
            return null;
        }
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
            //获取用户在线头像地址
            if(user.getAvatar()!=null&&!user.getAvatar().isEmpty()){
                String httpAvatar=remoteFileService.getPhotoUrl(user.getAvatar(),user.getPhonenumber()).getData();
                user.setHttpavatar(httpAvatar);
            }
            //向redis缓存用户资料
            userRedis.updateUserProfile(user);
            return  user;
        }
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
        LoginUser loginUser = remoteUserService.infoByUserId(userId).getData();
        if(loginUser==null){
            log.error("remoteUserService-error","loginUser is null");
            return null;
        }
        User user = new User();
        user.setUserId(loginUser.getSysUser().getUserId());
        user.setRoleKeys(loginUser.getRoles().stream().toList());
        user.setLoginDate(loginUser.getSysUser().getLoginDate());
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
