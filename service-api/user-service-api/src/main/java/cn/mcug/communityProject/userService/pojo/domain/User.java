package cn.mcug.communityProject.userService.pojo.domain;

import cn.mcug.communityProject.userService.pojo.Entity.UserAddress;
import cn.mcug.communityProject.userService.pojo.Entity.UserRealProfile;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class User {
    private long userId;
    private String phone;
    private String sex;
    private String avatar;
    private String status;
    //    private List<Role> roles;
    private UserAddress address;
    private UserRealProfile realProfile;
}
