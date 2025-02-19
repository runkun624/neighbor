package cn.mcug.communityProject.userService.pojo.Vo;

import cn.mcug.communityProject.userService.pojo.Entity.UserProfile;
import lombok.Data;

@Data
public class UserVo {
    private long userId;
    private String phone;
    private String realName;
    private String idNumber;
    private UserProfile userProfile;
}
