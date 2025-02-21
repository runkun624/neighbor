package cn.mcug.communityProject.userService.pojo.Dto;

import lombok.Data;

@Data
public class PhoneVerifyDto {
    private String phone;
    private String accessToken;
}
