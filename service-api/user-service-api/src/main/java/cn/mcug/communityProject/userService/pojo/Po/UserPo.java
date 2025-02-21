package cn.mcug.communityProject.userService.pojo.Po;

import cn.mcug.communityProject.userService.pojo.Entity.User;
import cn.mcug.communityProject.userService.pojo.Entity.UserProfile;
import cn.mcug.communityProject.userService.pojo.Entity.UserRealProfile;
import lombok.Data;

/**
 * 聚合用户信息
 *
 * @author wenyuhang
 */
@Data
public class UserPo {
    User user;
    UserProfile userProfile;
    UserRealProfile userRealProfile;
}