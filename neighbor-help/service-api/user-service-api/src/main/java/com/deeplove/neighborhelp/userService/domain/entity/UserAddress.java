package com.deeplove.neighborhelp.userService.domain.entity;

import com.deeplove.community.common.core.type.AddressRole;
import com.deeplove.neighborhelp.userService.domain.vao.StandardAddress;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress {
    @TableId
    Long addressId;
    Long userId;
    String userAddress;
    StandardAddress standardAddress;
    AddressRole urole;

    public UserAddress(Long addressId,
                       Long userId,
                       String userAddress,
                       String addressName,
                       String address,
                       long latitude,
                       long longitude,
                       String urole) {
        this.addressId = addressId;
        this.userId = userId;
        this.userAddress = userAddress;
        this.standardAddress = new StandardAddress(addressName, address, latitude, longitude);
        this.urole = AddressRole.valueOf(urole);
    }
}
