package cn.mcug.communityProject.userService.domain.aggregate;

import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import cn.mcug.communityProject.userService.domain.entity.UserRealProfile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class User {
    /**
     * 用户id和元数据
     */
    private long userId;
    private String phone;
    private String sex;
    private String avatar;
    private String status;

    /**
     * 用户业务资料
     */
    private List<UserAddress> addresses;
    private List<UserContact> contacts;

    /**
     * 用户真实资料
     */
    private UserRealProfile realProfile;

    public static Long generateUserId() {
        return System.currentTimeMillis();
    }

    public void login() {

    }

    public void logout() {

    }
}
