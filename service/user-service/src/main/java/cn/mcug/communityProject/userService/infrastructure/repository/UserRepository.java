package cn.mcug.communityProject.userService.infrastructure.repository;

import cn.mcug.communityProject.ruoyi.sdk.IController.ITokenController;
import cn.mcug.communityProject.userService.infrastructure.feignClient.ISysUserClient;
import cn.mcug.communityProject.userService.domain.IRepository.IUserRepository;
import cn.mcug.communityProject.userService.infrastructure.mapper.UserMapper;
import cn.mcug.communityProject.userService.domain.entity.SysUser;
import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import cn.mcug.communityProject.userService.domain.entity.UserRealProfile;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserRepository implements IUserRepository {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ISysUserClient sysUserClient;
    @Autowired
    private RedisTemplate<Long, Object> redisTemplate;
    @Autowired
    private ITokenController tokenController;

    @Override
    public void save(User user) {
        if (userMapper.updateUser(user) == 0){
            userMapper.insertUser(user);
        }
    }

    @Override
    public void saveUserProfile(User user) {

    }

    @Override
    public void saveUserRealProfile(User user) {

    }

    public User getUser(long userId) {
        User user = (User) redisTemplate.opsForValue().get(userId);
        if (user != null) {
            return user;
        }
        // 获取用户元信息
        SysUser sysUser = sysUserClient.getUser(userId);
        // 获取用户实名信息
        UserRealProfile userRealProfile = userMapper.getUserRealProfile(sysUser.getUserId());
        // 获取用户地址信息
        List<UserAddress> userAddressList = userMapper.getUserAddress(sysUser.getUserId());
        // 获取用户联系人信息
        List<UserContact> userContactList = userMapper.getUserContact(sysUser.getUserId());
        // 封装用户信息
        user = User.builder()
                .userId(sysUser.getUserId())
                .phone(sysUser.getPhone())
                .sex(sysUser.getSex())
                .avatar(sysUser.getAvatar())
                .status(sysUser.getStatus())
                .addresses(userAddressList)
                .contacts(userContactList)
                .realProfile(userRealProfile)
                .build();
        redisTemplate.opsForValue().set(userId, user);
        return user;
    }

    public User getUserByPhone(String phone) {
        // 从redis中获取用户信息
        User user = (User) redisTemplate.opsForValue().get(phone);
        if (user != null) {
            return user;
        }
        user = userMapper.getUserByPhone(phone);
        if (user != null) {
            redisTemplate.opsForValue().set(Long.valueOf(phone), user);
            return user;
        }
        return null;
    }

    public String getPhoneByWxCode(String code) {
        return null;
    }

    @Override
    public void saveUserAddresses(User user) {

    }

    @Override
    public void deleteUserAddresses(long userId, List<Long> deletedAddresses) {

    }
}
