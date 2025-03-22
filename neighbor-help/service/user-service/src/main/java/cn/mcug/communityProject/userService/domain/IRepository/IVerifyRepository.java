package cn.mcug.communityProject.userService.domain.IRepository;

import cn.mcug.communityProject.userService.interfaces.dto.FacialVerifyDto;
import cn.mcug.communityProject.userService.interfaces.dto.VerifyResultDto;

public interface IVerifyRepository {
    String getPhoneCode(String phone);

    boolean sendPhoneCode(String phone, String code);

    String getVerifyCode(String phone);

    VerifyResultDto checkVerifyResult(String verifyResult);

    boolean checkProfileMd5(FacialVerifyDto facialVerifyDto, VerifyResultDto verifyResultDto);
}
