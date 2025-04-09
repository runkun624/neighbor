package com.deeplove.neighborhelp.userService.domain.IRepository;

import com.deeplove.neighborhelp.userService.interfaces.dto.FacialVerifyDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.VerifyResultDto;

public interface IVerifyRepository {
    String getPhoneCode(String phone);

    boolean sendPhoneCode(String phone,String codeType);

    String getVerifyCode(String phone);

    VerifyResultDto checkVerifyResult(String verifyResult);

    boolean checkProfileMd5(FacialVerifyDto facialVerifyDto, VerifyResultDto verifyResultDto);
}
