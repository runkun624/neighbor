package cn.mcug.communityProject.userService.pojo.Dto;

import lombok.Data;

@Data
public class FacialVerifyDto {
    String realName;
    String idNumber;
    String verifyResult;
}
