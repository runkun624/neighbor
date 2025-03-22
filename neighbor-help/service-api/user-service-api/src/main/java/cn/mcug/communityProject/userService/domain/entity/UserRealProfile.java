package cn.mcug.communityProject.userService.domain.entity;

import lombok.Data;

@Data
public class UserRealProfile {
    long userId;
    String realName;
    String idNumber;
}
