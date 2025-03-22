package com.deeplove.neighborhelp.userService.infrastructure.redis;

import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import org.springframework.stereotype.Service;

@Service
public class UserRedis {
//    @Autowired
//    RedisTemplate<String,Object> userProfile;
//    @Autowired
//    RedisTemplate<String,Object> userSysInfo;
    public boolean updateUserProfile(User user){
        // todo 处理上层传入的user数据
        return true;
    }
}
