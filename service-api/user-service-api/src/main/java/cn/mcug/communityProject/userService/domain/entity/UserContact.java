package cn.mcug.communityProject.userService.domain.entity;

import cn.mcug.communityProject.common.core.type.ContactRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserContact {
    private long contactId;
    private long userId;
    private String contactName;
    private String contactPhone;
    private ContactRole contactRole;
}
