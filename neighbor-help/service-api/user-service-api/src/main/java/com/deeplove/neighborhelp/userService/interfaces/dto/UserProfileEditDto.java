package com.deeplove.neighborhelp.userService.interfaces.dto;

import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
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
