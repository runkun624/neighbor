package com.deeplove.neighborhelp.userService.interfaces.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoByIdVo {
    private Long userId;

    private String userName;
    private String avatar;

    private String nickName;
    private String realName;
}
