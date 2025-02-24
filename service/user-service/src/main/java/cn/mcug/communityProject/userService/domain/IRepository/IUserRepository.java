package cn.mcug.communityProject.userService.domain.IRepository;

import cn.mcug.communityProject.userService.domain.aggregate.User;

import java.util.List;

public interface IUserRepository {

    /**
     * 保存用户基本信息：登陆信息、元信息
     *
     * @param user
     */
    void save(User user);

    /**
     * 保存用户资料信息
     */
    void saveUserProfile(User user);

    /**
     * 保存用户实名资料
     *
     * @param user
     */
    void saveUserRealProfile(User user);

    User getUser(long userId);

    User getUserByPhone(String phone);

    String getPhoneByWxCode(String code);

    void saveUserAddresses(User user);

    void deleteUserAddresses(long userId, List<Long> deletedAddresses);
}
