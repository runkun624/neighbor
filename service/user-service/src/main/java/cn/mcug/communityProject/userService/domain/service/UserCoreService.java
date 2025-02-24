package cn.mcug.communityProject.userService.domain.service;

import cn.mcug.communityProject.userService.domain.IRepository.IUserRepository;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.userService.domain.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserCoreService {
    private IUserRepository userRepository;

    public void setUserLogin(User user) {

    }

    public String getWxUserPhone(String code) {
    }

    public User createUser(String phone) {
    }
}
