package cn.mcug.communityProject.userService.interfaces.dto;

import lombok.Data;

@Data
public class FacialVerifyDto {
    String realName;
    String idNumber;
    String verifyResult;
}
