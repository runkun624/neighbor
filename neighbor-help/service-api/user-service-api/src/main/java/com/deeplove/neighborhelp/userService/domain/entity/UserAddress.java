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
public class UserAddress extends StandardAddress{
    @TableId
    Long addressId;
    Long userId;
    String userAddress;
    AddressRole urole;
    Integer isDefault;

}
