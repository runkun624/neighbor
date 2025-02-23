package cn.mcug.communityProject.userService.domain.entity;

import cn.mcug.communityProject.userService.domain.vao.AddressRole;
import cn.mcug.communityProject.userService.domain.vao.StandardAddress;
import lombok.Data;

@Data
public class UserAddress {
    long addressId;
    long userId;
    String userAddress;
    StandardAddress standardAddress;
    AddressRole urole;
}
