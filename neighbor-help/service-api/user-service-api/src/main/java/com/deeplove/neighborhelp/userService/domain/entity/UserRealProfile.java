package com.deeplove.neighborhelp.userService.domain.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class UserRealProfile {
    @JsonSerialize(using = ToStringSerializer.class)
    long userId;
    String realName;
    String idNumber;
}
