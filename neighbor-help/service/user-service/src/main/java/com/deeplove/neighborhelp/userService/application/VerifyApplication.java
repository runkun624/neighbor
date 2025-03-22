package com.deeplove.neighborhelp.userService.application;

import com.deeplove.neighborhelp.userService.domain.IRepository.IVerifyRepository;
import com.deeplove.neighborhelp.userService.interfaces.dto.FacialVerifyDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.VerifyResultDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VerifyApplication {
    @Autowired
    private IVerifyRepository verifyRepository;

    public boolean checkVerified(FacialVerifyDto facialVerifyDto) {
        VerifyResultDto verifyResultDto = verifyRepository.checkVerifyResult(facialVerifyDto.getVerifyResult());
        if (verifyResultDto.getErrcode() != 0 || verifyResultDto.getIdentify_ret() != 0) return false;
        return verifyRepository.checkProfileMd5(facialVerifyDto,verifyResultDto);

    }
}
