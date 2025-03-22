package com.deeplove.neighborhelp.userService.interfaces.dto;

import lombok.Data;

@Data
public class FacialVerifyDto {
    private String realName;
    private String idNumber;
    private String verifyResult;

    private String identify_ret;
    private String id_card_number_md5;
    private String name_utf8_md5;
}
