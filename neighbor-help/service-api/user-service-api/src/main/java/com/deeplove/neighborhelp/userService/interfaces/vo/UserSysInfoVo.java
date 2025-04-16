package com.deeplove.neighborhelp.userService.interfaces.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
    @JsonSerialize(using = ToStringSerializer.class)
    Long userId;
    List<String> roles;
    Long loginTime;
}
