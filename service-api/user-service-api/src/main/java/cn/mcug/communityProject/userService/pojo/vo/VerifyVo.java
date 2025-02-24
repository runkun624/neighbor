package cn.mcug.communityProject.userService.pojo.vo;

import lombok.Data;

@Data
public class VerifyVo {
    private long userId;
    private String realName;
    private String idNumber;
}
