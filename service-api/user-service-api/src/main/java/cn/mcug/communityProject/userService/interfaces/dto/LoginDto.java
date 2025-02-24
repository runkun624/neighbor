package cn.mcug.communityProject.userService.interfaces.dto;

import lombok.Data;

@Data
public class LoginDto {
    String phone;
    String accessToken;
}
