package com.deeplove.neighborhelp.userService.domain.entity;

import com.deeplove.neighborhelp.userService.domain.enums.AddressRole;
import com.deeplove.neighborhelp.userService.domain.vao.StandardAddress;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress extends StandardAddress{
    @TableId
    private Long addressId;
    private Long userId;
    private String userAddress;
    private AddressRole urole;
    private Integer isDefault;
    private Date createTime;
    private Date updateTime;

}
