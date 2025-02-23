package cn.mcug.communityProject.userService.domain.repository;

import cn.mcug.communityProject.userService.api.feign.ISysUserClient;
import cn.mcug.communityProject.userService.mapper.UserMapper;
import cn.mcug.communityProject.userService.pojo.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserRepository {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ISysUserClient sysUserClient;
    @Autowired
    private RedisTemplate<Long, Object> redisTemplate;

    public User getUser(long loginId) {
        // 获取用户元信息
        sysUserClient.getUser(loginId);

        // 获取用户实名信息
        return null;
    }
}
