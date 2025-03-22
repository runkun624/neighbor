package cn.mcug.communityProject.userService.infrastructure.redis;

import cn.mcug.communityProject.userService.domain.aggregate.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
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
