package com.deeplove.neighborhelp.userService.interfaces.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoByIdVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    private String userName;
    private String avatar;

    private String nickName;
    private String realName;

    private String phoneNumber;
}
