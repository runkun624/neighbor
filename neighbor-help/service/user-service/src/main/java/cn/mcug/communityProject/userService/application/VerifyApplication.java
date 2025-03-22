package cn.mcug.communityProject.userService.application;

import cn.mcug.communityProject.userService.domain.IRepository.IVerifyRepository;
import cn.mcug.communityProject.userService.interfaces.dto.FacialVerifyDto;
import cn.mcug.communityProject.userService.interfaces.dto.VerifyResultDto;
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
