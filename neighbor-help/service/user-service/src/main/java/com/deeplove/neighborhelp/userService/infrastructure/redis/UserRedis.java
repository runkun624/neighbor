package com.deeplove.neighborhelp.userService.infrastructure.redis;

import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.constant.RedisKeyConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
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
        // 缓存用户系统信息
        String sysInfoKey = "user:sysinfo:" + user.getUserId();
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
        profileMap.put("realName", user.getRealName());
        profileMap.put("idNumber", user.getIdNumber());
        profileHashOps.putAll(profileKey, profileMap);
        return true;
    }

    /**
     * 根据用户id获取redis中的用户信息
     *
     * @param
     * @return
     */
    public Map<Object, Object> getUserProfile(Long userId){
        String profileKey=RedisKeyConstants.USER_PROFILE + userId;
        HashOperations<String, Object, Object> hashOps = redisTemplate.opsForHash();

        return hashOps.entries(profileKey);
    }



}
