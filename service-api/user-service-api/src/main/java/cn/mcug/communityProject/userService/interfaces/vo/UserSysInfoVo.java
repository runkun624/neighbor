package cn.mcug.communityProject.userService.interfaces.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserSysInfoVo {
    Long userId;
    List<String> roles;
    Long loginDate;
}
