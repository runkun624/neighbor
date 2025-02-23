package cn.mcug.communityProject.userService.domain.entity;

import lombok.Data;

@Data
public class SysUser {
    private long userId;
    private String phone;
    private String sex;
    private String avatar;
    private String status;
}
