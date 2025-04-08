package com.deeplove.neighborhelp.userService.interfaces.dto;

import lombok.Data;

@Data
public class PhoneVerifyDto {
    private String phone;
    private String accessCodeOld;
}
