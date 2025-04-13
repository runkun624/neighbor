package com.deeplove.neighborhelp.userService.domain.IRepository;

import com.deeplove.neighborhelp.userService.domain.aggregate.User;

public interface ISysUserRepository {
    User getSysUserByPhone(String phone);

    Long save(User user);

    User getSysUserById(Long userId);

    boolean updateOnly(User user);

    User getUserSysInfo(Long userId);

    User getUser(Long userId);

}
