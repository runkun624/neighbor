package com.deeplove.neighborhelp.userService.interfaces.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRealProfileEditDto extends BaseDto {
    private String realName;
    private String idNumber;
}
