package cn.mcug.communityProject.userService.interfaces.vo;

import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserBasicVo {
    private long userId;
    private String userFirstName;
    private String sex;
    private String invisiblePhone;
    private String avatar;
    private String status;
    private List<UserAddress> addresses;
}
