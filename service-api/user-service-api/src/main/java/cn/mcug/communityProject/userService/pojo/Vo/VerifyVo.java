package cn.mcug.communityProject.userService.pojo.Vo;

import lombok.Data;

@Data
public class VerifyVo {
    private long userId;
    private String realName;
    private String idNumber;
}
