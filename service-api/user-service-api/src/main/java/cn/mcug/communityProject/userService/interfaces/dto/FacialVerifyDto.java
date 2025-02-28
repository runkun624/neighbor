package cn.mcug.communityProject.userService.interfaces.dto;

import lombok.Data;

@Data
public class FacialVerifyDto {
    String realName;
    String idNumber;
    String verifyResult;

    String identify_ret;
    String id_card_number_md5;
    String name_utf8_md5;
}
