package com.deeplove.neighborhelp.userService.interfaces.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BaseDto {
    private Long userId;
    private String accessToken;
}
