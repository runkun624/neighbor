package cn.mcug.communityProject.userService.domain;

import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import cn.mcug.communityProject.userService.domain.entity.UserRealProfile;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class User {
    private long userId;
    private String phone;
    private String sex;
    private String avatar;
    private String status;
    //    private List<Role> roles;
    private List<UserAddress> addresses;
    private List<UserContact> contacts;
    private UserRealProfile realProfile;
}
