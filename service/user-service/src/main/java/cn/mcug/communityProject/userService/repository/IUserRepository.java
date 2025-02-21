package cn.mcug.communityProject.userService.repository;

import cn.mcug.communityProject.userService.mapper.UserMapper;
import cn.mcug.communityProject.userService.pojo.Po.UserPo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public interface IUserRepository {

    void saveUser(UserPo userPo);
}
