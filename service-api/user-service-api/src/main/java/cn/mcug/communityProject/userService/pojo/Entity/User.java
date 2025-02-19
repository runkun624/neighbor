package cn.mcug.communityProject.userService.pojo.Entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class User {
    private long userId;
    private String phone;
    private String realName;
    private String idNumber;
}
