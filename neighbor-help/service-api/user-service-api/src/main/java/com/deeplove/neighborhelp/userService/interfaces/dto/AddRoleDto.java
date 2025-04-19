package com.deeplove.neighborhelp.userService.interfaces.dto;

import lombok.Data;

@Data
public class AddRoleDto {
    private Long userId;
    private String roleKey;
}
