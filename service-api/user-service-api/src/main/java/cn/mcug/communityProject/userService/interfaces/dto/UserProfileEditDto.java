package cn.mcug.communityProject.userService.interfaces.dto;

import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileEditDto extends BaseDto{
    private String sex;
    private String avatar;

    private List<Long> deletedAddresses;
    private List<UserAddress> addresses;

    private List<Long> deletedContacts;
    private List<UserContact> contacts;
}
