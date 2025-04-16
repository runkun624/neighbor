package com.deeplove.neighborhelp.userService.interfaces.vo;

import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.ruoyi.common.core.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileVo {
    @JsonSerialize(using = ToStringSerializer.class)
    Long userId;
    String phone;
    String sex;
    Integer age;
    String avatar;
    /**
     * 只返回姓
     */
    String realName;
    String remark;
    String idNumber;
    /**
     * 只返回默认地址
     */
    UserAddress addresses;

    List<UserContact> contacts;
}
