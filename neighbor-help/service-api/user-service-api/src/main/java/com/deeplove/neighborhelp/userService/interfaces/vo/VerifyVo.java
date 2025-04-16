package com.deeplove.neighborhelp.userService.interfaces.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class VerifyVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private long userId;
    private String realName;
    private String idNumber;
}
