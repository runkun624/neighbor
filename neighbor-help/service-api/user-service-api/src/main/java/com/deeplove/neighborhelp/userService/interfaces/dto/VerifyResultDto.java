package com.deeplove.neighborhelp.userService.interfaces.dto;

import lombok.Data;

@Data
public class VerifyResultDto {
    private int errcode;
    private String errmsg;
    private int identify_ret;
    private String identify_time;
    private String validate_data;
    private String openid;
    private String user_id_key;
    private long finish_tie;
    private String id_card_number_md5;
    private String name_utf8_md5;
}
