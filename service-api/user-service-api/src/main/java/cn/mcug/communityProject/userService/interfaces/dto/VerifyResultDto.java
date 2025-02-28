package cn.mcug.communityProject.userService.interfaces.dto;

import lombok.Data;

@Data
public class VerifyResultDto {
    int errcode;
    String errmsg;
    int identify_ret;
    String identify_time;
    String validate_data;
    String openid;
    String user_id_key;
    long finish_tie;
    String id_card_number_md5;
    String name_utf8_md5;
}
