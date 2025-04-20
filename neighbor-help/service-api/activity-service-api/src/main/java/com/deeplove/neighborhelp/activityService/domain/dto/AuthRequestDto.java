package com.deeplove.neighborhelp.activityService.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthRequestDto {
    @NotBlank(message = "认证类型不能为空")
    private String authType; // social_organization/love_organization
    // 验证信息
    private String userRealName;//运营者的真实姓名
    private String phone;
    //填入信息
    private String address;
    private String email;
    private String orgName;//认证称号、组织名称
}
