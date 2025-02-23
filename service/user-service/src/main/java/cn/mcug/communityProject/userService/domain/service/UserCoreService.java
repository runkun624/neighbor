package cn.mcug.communityProject.userService.domain.service;

import cn.mcug.communityProject.userService.domain.User;
import cn.mcug.communityProject.userService.domain.repository.impl.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserCoreService {
    @Autowired
    private UserRepository userRepository;

    public String getWxUserPhone(String code) {
    }

    public User createUser(String phone) {
    }
}
