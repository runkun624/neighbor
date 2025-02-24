package cn.mcug.communityProject.userService.infrastructure.mapper;

import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import cn.mcug.communityProject.userService.domain.entity.UserRealProfile;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {
    UserRealProfile getUserRealProfile(long userId);

    List<UserAddress> getUserAddress(long userId);

    List<UserContact> getUserContact(long userId);

    User getUserByPhone(String phone);

    int updateUser(User user);

    void insertUser(User user);
}
