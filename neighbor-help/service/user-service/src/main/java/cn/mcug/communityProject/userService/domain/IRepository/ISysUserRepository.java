package cn.mcug.communityProject.userService.domain.IRepository;

import cn.mcug.communityProject.userService.domain.aggregate.User;

public interface ISysUserRepository {
    User getSysUserByPhone(String phone);

    Long save(User user);

    User getSysUserById(Long userId);

    boolean updateOnly(User user);

    User getUserSysInfo(Long userId);
}
