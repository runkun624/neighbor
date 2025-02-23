package cn.mcug.communityProject.userService.service;

import cn.mcug.communityProject.userService.domain.repository.UserRepository;
import cn.mcug.communityProject.userService.pojo.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public void login(String phone) {

    }

    public void logout(long loginId) {

    }

    public void updatePhone(String phone) {
    }

    public void getUserInfoPublic(Long id) {

    }

    public void getUserInfoSelf(long loginId) {
        User user = userRepository.getUser(loginId);
    }
}
