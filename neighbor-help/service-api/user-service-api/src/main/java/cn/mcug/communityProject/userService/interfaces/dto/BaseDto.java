package cn.mcug.communityProject.userService.interfaces.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BaseDto {
    private Long userId;
    private String accessToken;
}
