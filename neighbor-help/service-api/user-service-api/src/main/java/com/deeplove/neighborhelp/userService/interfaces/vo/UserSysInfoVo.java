package com.deeplove.neighborhelp.userService.interfaces.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserSysInfoVo {
    Boolean login;
    String authorization;
    Long userId;
    List<String> roles;
    Long loginTime;
}
