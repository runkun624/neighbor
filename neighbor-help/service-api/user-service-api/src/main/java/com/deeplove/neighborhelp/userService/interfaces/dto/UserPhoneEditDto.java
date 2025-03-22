package com.deeplove.neighborhelp.userService.interfaces.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserPhoneEditDto extends BaseDto{
    private String newPhone;
    private String oldAccessCode;
    private String newAccessCode;
}
