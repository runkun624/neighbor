package cn.mcug.communityProject.userService.pojo.dto;

import lombok.Data;

@Data
public class FacialVerifyDto {
    String realName;
    String idNumber;
    String verifyResult;
}
