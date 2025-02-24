package cn.mcug.communityProject.userService.service;

import cn.mcug.communityProject.userService.domain.IRepository.IUserRepository;
import cn.mcug.communityProject.userService.domain.service.UserCoreService;
import cn.mcug.communityProject.userService.pojo.dto.UserProfileEditDto;
import cn.mcug.communityProject.userService.pojo.vo.UserBasicVo;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.utils.VOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class UserService {
    private IUserRepository userRepository;
    @Autowired
    private UserCoreService userCoreService;

    public boolean login(String phone) {
        User user = userRepository.getUserByPhone(phone);
        if (user == null) {
            user = User.builder()
                    .phone(phone)
                    .build();
        }
        user.login();
        userRepository.save(user);
        return true;
    }

    public boolean logout(long loginId) {
        User user = userRepository.getUser(loginId);
        user.logout();
        userRepository.save(user);
        return true;
    }

    public boolean deleteUser(long loginId) {
        User user = userRepository.getUser(loginId);
        user.setStatus("1");
        userRepository.save(user);
        return true;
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
        return userRepository.getPhoneByWxCode(code);
    }

    public boolean updateUserProfile(UserProfileEditDto userProfileEditDto) {
        User user = userRepository.getUser(userProfileEditDto.getUserId());
        if (user == null || user.getStatus().equals("1")) {
            return false;
        }
        // 更新用户基本资料
        User user = User.builder()
                .userId(userProfileEditDto.getUserId())
                .sex(userProfileEditDto.getSex())
                .avatar(userProfileEditDto.getAvatar())
                .build();
        userRepository.saveUserProfile(user);

        //
        if (userProfileEditDto.getDeletedAddresses() != null) {
            userRepository.deleteUserAddresses(user.getUserId(), userProfileEditDto.getDeletedAddresses());
        }

        return false;
    }
}
