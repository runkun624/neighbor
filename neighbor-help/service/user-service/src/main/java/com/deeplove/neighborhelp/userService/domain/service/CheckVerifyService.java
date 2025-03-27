package com.deeplove.neighborhelp.userService.domain.service;

import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.repository.SysUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CheckVerifyService {
    @Autowired
    SysUserRepository sysUserRepository;
    public User CheckVerify(Long userId){
        User user=sysUserRepository.getSysUserById(userId);
        return user;
    }

}
