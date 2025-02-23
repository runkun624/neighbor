package cn.mcug.communityProject.userService.service;

import cn.mcug.communityProject.userService.domain.repository.impl.UserRepository;
import cn.mcug.communityProject.userService.domain.service.UserCoreService;
import cn.mcug.communityProject.userService.pojo.Vo.UserBasicVo;
import cn.mcug.communityProject.userService.domain.User;
import cn.mcug.communityProject.utils.VOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserCoreService userCoreService;

    public boolean login(String phone) {
        User user = userRepository.getUserByPhone(phone);
        if (user != null) {
            return true;
        }
        user = userCoreService.createUser(phone);
    }

    public void logout(long loginId) {

    }

    public void updatePhone(long loginId, String phone) {

    }

    public UserBasicVo getUserInfoPublic(long userId) {
        User user = userRepository.getUser(userId);
        if (user == null) {
            return null;
        }
        UserBasicVo userBasicVo = VOConverter.of(UserBasicVo.class).convert(user);
        userBasicVo.setInvisiblePhone(user.getPhone().substring(0, 3));
        return userBasicVo;
    }

    public UserBasicVo getUserInfoSelf(long id) {
        // todo: 待定
        User user = userRepository.getUser(id);
        if (user == null) {
            return null;
        }
        UserBasicVo userBasicVo = VOConverter.of(UserBasicVo.class).convert(user);
        userBasicVo.setInvisiblePhone(user.getPhone().substring(0, 3));
        return userBasicVo;
    }

    public String getWxUserPhone(String code) {
        return userCoreService.getWxUserPhone(code);
    }
}
