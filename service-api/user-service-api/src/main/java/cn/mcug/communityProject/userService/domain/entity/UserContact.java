package cn.mcug.communityProject.userService.domain.entity;

import cn.mcug.communityProject.userService.pojo.type.ContactRole;
import lombok.Data;

@Data
public class UserContact {
    private long contactId;
    private long userId;
    private String contactName;
    private String contactPhone;
    private ContactRole contactRole;
}
