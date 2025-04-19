package com.deeplove.neighborhelp.userService.infrastructure.redis;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.constant.RedisKeyConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class UserRedis {
    @Autowired
    @Qualifier("stringObjectRedisTemplate")
    RedisTemplate<String,Object> redisTemplate;


    /**
     * 保存用户登录的信息
     * @param user
     * @return
     */
    public boolean updateUserProfile(User user){
        if(user==null){
            return false;
        }
        for(int i=0;i<5;i++){
            if(updateUserProfile0(user)){
                return  true;
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                log.error("redis-sleepException",e);
            }
        }
        return false;
    }

    /**
     * 更新redis里面的用户信息，包括系统信息和用户信息
     * @param user
     * @return
     */
    private boolean updateUserProfile0(User user) {
        try{
            // 缓存用户系统信息
            String sysInfoKey = RedisKeyConstants.SYS_USER_PROFILE + user.getUserId();
            HashOperations<String, String, Object> sysInfoHashOps = redisTemplate.opsForHash();
            Map<String, Object> sysInfoMap = new HashMap<>();
            sysInfoMap.put("userId", user.getUserId());
            sysInfoMap.put("roles", user.getRoleKeys());
            sysInfoMap.put("loginTime", user.getLoginDate());
            sysInfoHashOps.putAll(sysInfoKey, sysInfoMap);

            // 缓存用户个人资料信息
            String profileKey = RedisKeyConstants.USER_PROFILE + user.getUserId();
            HashOperations<String, String, Object> profileHashOps = redisTemplate.opsForHash();
            Map<String, Object> profileMap = new HashMap<>();
            profileMap.put("userId", user.getUserId());
            profileMap.put("phone", user.getPhonenumber());
            profileMap.put("sex", user.getSex());
            profileMap.put("birthday", user.getBirthday());
            profileMap.put("avatar", user.getAvatar());
            profileMap.put("httpAvatar", user.getHttpavatar());
            profileMap.put("realName", user.getRealName());
            profileMap.put("idNumber", user.getIdNumber());
            profileMap.put("remark", user.getRemark());
            profileHashOps.putAll(profileKey, profileMap);
            return true;
        }catch (Exception e){
            log.error("redis-error",e);
            e.printStackTrace();
            return false;
        }
    }


    public boolean updateUserInfo(User user){
        if(user==null){
            return false;
        }
        for(int i=0;i<5;i++){
            if(updateUserInfo0(user)){
                return  true;
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                log.error("redis-sleepException",e);
            }
        }
        return false;
    }

    /**
     * 更新redis用户信息
     * @param user
     * @return
     */
    private boolean updateUserInfo0(User user) {
        try{
            String profileKey = RedisKeyConstants.USER_PROFILE + user.getUserId();
            HashOperations<String, String, Object> profileHashOps = redisTemplate.opsForHash();
            profileHashOps.put(profileKey,"userId", user.getUserId());
            profileHashOps.put(profileKey,"phone", user.getPhonenumber());
            profileHashOps.put(profileKey,"sex", user.getSex());
            profileHashOps.put(profileKey,"birthday", user.getBirthday());
            profileHashOps.put(profileKey,"realName", user.getRealName());
            profileHashOps.put(profileKey,"idNumber", user.getIdNumber());
            profileHashOps.put(profileKey,"remark", user.getRemark());
            return true;
        }catch (Exception e){
            log.error("redis-error",e);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据用户id获取redis中的用户信息
     * @param
     * @return
     */
    public Map<Object, Object> getUserProfile(Long userId){
        String profileKey=RedisKeyConstants.USER_PROFILE + userId;
        HashOperations<String, Object, Object> hashOps = redisTemplate.opsForHash();
        return hashOps.entries(profileKey);
    }

    /**
     * 更新用户角色缓存
     * @param userId
     * @param roleKey
     */
    @DS("master")
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public void updateUserRole(Long userId,String roleKey){
        String sysInfoKey = RedisKeyConstants.SYS_USER_PROFILE +userId;
        HashOperations<String, Object, Object> hashOps = redisTemplate.opsForHash();
        List<String> roleKeys=(List<String>) hashOps.get(sysInfoKey,"roles");
        roleKeys.add(roleKey);
        hashOps.put(sysInfoKey, "roles", roleKeys);
    }

    /**
     * 更新头像缓存
     * @param user
     */
    public void updateUserAvatar(User user){
        String profileKey=RedisKeyConstants.USER_PROFILE + user.getUserId();
        HashOperations<String, Object, Object> hashOps = redisTemplate.opsForHash();
        hashOps.put(profileKey, "httpAvatar",user.getHttpavatar());
        hashOps.put(profileKey,"avatar", user.getAvatar());
    }

    /**
     * 删除用户信息缓存
     * @param userId
     * @return
     */
    public boolean deleteUserProfile(Long userId){
        try {
            // 构建系统信息和个人资料信息的键
            String sysInfoKey = RedisKeyConstants.SYS_USER_PROFILE + userId;
            String profileKey = RedisKeyConstants.USER_PROFILE + userId;

            // 删除系统信息键
            redisTemplate.delete(sysInfoKey);
            log.info("成功删除 Redis 中的系统信息，key: {}", sysInfoKey);

            // 删除个人资料信息键
            redisTemplate.delete(profileKey);
            log.info("成功删除 Redis 中的个人资料信息，key: {}", profileKey);
            return true;
        } catch (Exception e) {
            log.error("删除 Redis 中的用户信息失败，userId: {}", userId, e);
            return false;
        }
    }

}
