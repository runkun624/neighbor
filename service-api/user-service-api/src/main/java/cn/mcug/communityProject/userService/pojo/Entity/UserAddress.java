package cn.mcug.communityProject.userService.pojo.Entity;

import cn.mcug.communityProject.userService.pojo.Vao.AddressRole;
import cn.mcug.communityProject.userService.pojo.Vao.StandardAddress;
import lombok.Data;

@Data
public class UserAddress {
    long addressId;
    long userId;
    String userAddress;
    StandardAddress standardAddress;
    AddressRole urole;
}
