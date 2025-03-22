package com.deeplove.neighborhelp.userService.interfaces.vo;

import lombok.Data;

@Data
public class VerifyVo {
    private long userId;
    private String realName;
    private String idNumber;
}
